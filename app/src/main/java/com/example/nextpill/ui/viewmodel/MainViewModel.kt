package com.example.nextpill.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nextpill.data.local.AppDatabase
import com.example.nextpill.data.model.DailyLog
import com.example.nextpill.data.model.Medicine
import com.example.nextpill.data.repository.MedicineRepository
import com.example.nextpill.reminders.ReminderManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MedicineRepository

    private val _medicines = MutableStateFlow<List<Medicine>>(emptyList())
    val medicines: StateFlow<List<Medicine>> = _medicines.asStateFlow()

    /** Today's live progress: doses taken TODAY / total medicines today (resets each morning) */
    private val _todayAdherence = MutableStateFlow(0f)
    val todayAdherence = _todayAdherence.asStateFlow()

    /** Historical adherence: total doses taken across ALL days / total doses scheduled across ALL days */
    private val _overallAdherence = MutableStateFlow(0f)
    val overallAdherence = _overallAdherence.asStateFlow()

    // Keep this for backward-compat with HomeScreen summary card (shows today's progress)
    private val _adherencePercentage = MutableStateFlow(0f)
    val adherencePercentage = _adherencePercentage.asStateFlow()

    private val _streakDays = MutableStateFlow(0)
    val streakDays = _streakDays.asStateFlow()

    private val reminderManager = ReminderManager(application)
    private val dailyLogDao = AppDatabase.getDatabase(application).dailyLogDao()

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    init {
        val dao = AppDatabase.getDatabase(application).medicineDao()
        repository = MedicineRepository(dao)

        val timeTicker = MutableStateFlow(System.currentTimeMillis())
        viewModelScope.launch {
            while (true) {
                delay(10_000) // Check every 10 seconds
                timeTicker.value = System.currentTimeMillis()
            }
        }

        viewModelScope.launch {
            combine(repository.allMedicines, timeTicker) { list, _ -> list }.collect { list ->
                val today = dateFormatter.format(Date())
                // Check for medicines that need their daily reset (new day detected)
                val resetList = list.map { medicine ->
                    if (medicine.lastResetDate.isNotEmpty() && medicine.lastResetDate != today) {
                        archiveDayAndReset(medicine, medicine.lastResetDate, today)
                    } else if (medicine.lastResetDate.isEmpty()) {
                        // First time: just stamp today's date
                        val stamped = medicine.copy(lastResetDate = today)
                        repository.update(stamped)
                        stamped
                    } else {
                        medicine
                    }
                }
                val evaluatedList = resetList.map { evaluateMedicineStatus(it) }
                _medicines.value = evaluatedList
                calculateStats(evaluatedList)
                loadHistoricalStats()
            }
        }
    }

    /**
     * Called when a new day is detected for a medicine.
     * 1. Archives yesterday's dose data into DailyLog.
     * 2. Resets takenDoses and missedDoses to 0 for the new day.
     */
    private suspend fun archiveDayAndReset(medicine: Medicine, archivedDate: String, today: String): Medicine {
        // Archive yesterday
        val existingLog = dailyLogDao.getLogForDate(archivedDate)
        val totalDoses = medicine.frequency
        val takenForDay = medicine.takenDoses
        val missedForDay = medicine.missedDoses
        val newLog = DailyLog(
            date = archivedDate,
            totalDoses = (existingLog?.totalDoses ?: 0) + totalDoses,
            takenDoses = (existingLog?.takenDoses ?: 0) + takenForDay,
            missedDoses = (existingLog?.missedDoses ?: 0) + missedForDay,
            isStreakDay = (takenForDay + missedForDay) >= totalDoses && takenForDay == totalDoses
        )
        dailyLogDao.insertLog(newLog)

        // Reset for new day
        val reset = medicine.copy(
            takenDoses = 0,
            missedDoses = 0,
            isTaken = false,
            status = "Upcoming",
            lastResetDate = today
        )
        repository.update(reset)
        return reset
    }

    /**
     * Evaluate a medicine's real-time status with the MIDNIGHT FIX:
     * If scheduled time is in the future TODAY but the SAME time YESTERDAY
     * was more than 4 hours ago — that's a missed dose, not an upcoming one.
     */
    private fun evaluateMedicineStatus(medicine: Medicine): Medicine {
        // ── DURATION / EXPIRY CHECK ──────────────────────────────────────────────────
        if (medicine.durationDays > 0) {
            val elapsedMillis = System.currentTimeMillis() - medicine.startDateMillis
            val elapsedDays = elapsedMillis / (1000L * 60 * 60 * 24)
            if (elapsedDays >= medicine.durationDays) {
                return medicine.copy(status = "Completed")
            }
        }

        val currentDose = medicine.takenDoses + medicine.missedDoses

        // BUG FIX: When all slots are accounted for, check if they were ACTUALLY TAKEN
        // Previously this returned "Taken" even when all doses were auto-missed!
        if (currentDose >= medicine.frequency) {
            return when {
                medicine.takenDoses >= medicine.frequency ->
                    medicine.copy(status = "Taken")        // All doses genuinely taken ✅
                medicine.takenDoses == 0 ->
                    medicine.copy(status = "AllMissed")    // Every dose was missed ❌
                else ->
                    medicine.copy(status = "Taken")        // Partial (some taken, some missed) — still counts as done
            }
        }

        val timeString = medicine.times.split(",").getOrNull(currentDose) ?: return medicine
        val parts = timeString.split(":")
        if (parts.size < 2) return medicine

        val hour = parts[0].toIntOrNull() ?: 8
        val minute = parts[1].toIntOrNull() ?: 0

        val now = Calendar.getInstance()
        val today = dateFormatter.format(Date())

        val scheduledToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val diffHoursToday = (now.timeInMillis - scheduledToday.timeInMillis) / (1000.0 * 60.0 * 60.0)

        // ── MIDNIGHT FIX ────────────────────────────────────────────────────────────
        // Only applies to medicines that existed BEFORE today.
        // BUG FIX: If medicine was added today (lastResetDate == today), skip the
        // yesterday check — otherwise a medicine added at 00:30 with times "08:00,20:00"
        // would instantly treat yesterday's 08:00 and 20:00 as missed doses!
        val medicineAddedToday = medicine.lastResetDate == today

        if (diffHoursToday < 0.0 && !medicineAddedToday) {
            val scheduledYesterday = (scheduledToday.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -1)
            }
            val diffHoursYesterday =
                (now.timeInMillis - scheduledYesterday.timeInMillis) / (1000.0 * 60.0 * 60.0)

            return when {
                diffHoursYesterday > 4.0 -> {
                    // Yesterday's slot is past the 4h window — auto-mark as missed
                    viewModelScope.launch {
                        val newMissed = medicine.missedDoses + 1
                        val allDone = (medicine.takenDoses + newMissed) >= medicine.frequency
                        val newStatus = when {
                            !allDone -> "Upcoming"
                            medicine.takenDoses == 0 -> "AllMissed"
                            else -> "Taken"
                        }
                        repository.update(medicine.copy(missedDoses = newMissed, status = newStatus))
                    }
                    medicine.copy(status = "Missed")
                }
                diffHoursYesterday in 0.0..4.0 -> medicine.copy(status = "Overdue")
                else -> medicine.copy(status = "Upcoming")
            }
        }
        // ── END MIDNIGHT FIX ─────────────────────────────────────────────────────────

        return when {
            diffHoursToday > 4.0 -> {
                viewModelScope.launch {
                    val newMissed = medicine.missedDoses + 1
                    val allDone = (medicine.takenDoses + newMissed) >= medicine.frequency
                    val newStatus = when {
                        !allDone -> "Upcoming"
                        medicine.takenDoses == 0 -> "AllMissed"
                        else -> "Taken"
                    }
                    repository.update(medicine.copy(missedDoses = newMissed, status = newStatus))
                }
                medicine.copy(status = "Missed")
            }
            diffHoursToday > 0.0 -> medicine.copy(status = "Overdue")
            else -> medicine.copy(status = "Upcoming")
        }
    }

    fun addMedicine(medicine: Medicine) {
        viewModelScope.launch {
            val today = dateFormatter.format(Date())
            val id = repository.insert(medicine.copy(lastResetDate = today))
            val timesList = medicine.times.split(",")
            reminderManager.scheduleReminders(id, timesList)
        }
    }

    fun markAsTaken(medicine: Medicine) {
        viewModelScope.launch {
            val newCount = medicine.takenDoses + 1
            if ((newCount + medicine.missedDoses) >= medicine.frequency) {
                repository.update(medicine.copy(status = "Taken", isTaken = true, takenDoses = newCount))
            } else {
                repository.update(medicine.copy(takenDoses = newCount, status = "Upcoming"))
            }
        }
    }

    /**
     * Retroactively mark a MISSED dose as Taken.
     * Decrements missedDoses by 1, increments takenDoses by 1.
     * Status recalculates on the next 10-second evaluation tick.
     */
    fun markMissedAsTaken(medicine: Medicine) {
        if (medicine.missedDoses > 0) {
            viewModelScope.launch {
                val newMissed = medicine.missedDoses - 1
                val newTaken = medicine.takenDoses + 1
                val allDone = (newTaken + newMissed) >= medicine.frequency
                repository.update(
                    medicine.copy(
                        missedDoses = newMissed,
                        takenDoses = newTaken,
                        status = if (allDone) "Taken" else "Upcoming",
                        isTaken = allDone
                    )
                )
            }
        }
    }

    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch {
            repository.update(medicine)
            // Re-schedule reminders in case frequency/times changed
            val timesList = medicine.times.split(",")
            reminderManager.scheduleReminders(medicine.id, timesList)
        }
    }

    fun undoLastTaken(medicine: Medicine) {
        if (medicine.takenDoses > 0) {
            viewModelScope.launch {
                val newTaken = medicine.takenDoses - 1
                repository.update(medicine.copy(takenDoses = newTaken, status = "Upcoming"))
            }
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            repository.delete(medicine)
        }
    }

    // ── Stats ──────────────────────────────────────────────────────────────────────

    /**
     * TODAY's adherence: how many medicines are fully "Taken" today vs total active medicines.
     * This resets every morning (it's a daily progress indicator).
     *
     * OVERALL adherence: computed from DailyLog history.
     * Formula: sum(takenDoses) / sum(totalDoses) across every archived day.
     * This is the medically meaningful long-term metric.
     */
    private fun calculateStats(list: List<Medicine>) {
        if (list.isEmpty()) {
            _todayAdherence.value = 0f
            _adherencePercentage.value = 0f
            return
        }
        
        // Dose-based calculation: (total taken today / total scheduled today)
        val totalScheduled = list.sumOf { it.frequency }
        val totalTaken = list.sumOf { it.takenDoses }
        
        val todayPct = if (totalScheduled > 0) {
            (totalTaken.toFloat() / totalScheduled.toFloat()) * 100f
        } else 0f
        
        _todayAdherence.value = todayPct
        _adherencePercentage.value = todayPct
    }

    /**
     * Load streak + overall historical adherence from DailyLog.
     * Overall adherence = total doses taken (all time) / total doses scheduled (all time).
     * Falls back to today's live data if no log entries exist yet.
     */
    private fun loadHistoricalStats() {
        viewModelScope.launch {
            val logs = dailyLogDao.getRecentLogs(60)

            // ── Overall adherence from history ────────────────────────────────────
            if (logs.isNotEmpty()) {
                val totalScheduled = logs.sumOf { it.totalDoses }
                val totalTaken = logs.sumOf { it.takenDoses }
                // Also fold in today's live data (not yet archived)
                val todayScheduled = _medicines.value.sumOf { it.frequency }
                val todayTaken = _medicines.value.sumOf { it.takenDoses }
                val grandTotal = totalScheduled + todayScheduled
                val grandTaken = totalTaken + todayTaken
                _overallAdherence.value = if (grandTotal > 0)
                    (grandTaken.toFloat() / grandTotal.toFloat()) * 100f
                else 0f
            } else {
                // No history yet — fall back to today's live metric
                _overallAdherence.value = _todayAdherence.value
            }

            // ── Streak ──────────────────────────────────────────────────────────
            var streak = 0
            for (log in logs) {
                if (log.isStreakDay) streak++ else break
            }
            // Only add today to streak if medicines were GENUINELY all taken
            val todayAllTaken = _medicines.value.isNotEmpty() &&
                    _medicines.value.all { it.status == "Taken" && it.takenDoses >= it.frequency }
            if (todayAllTaken) streak++
            _streakDays.value = streak
        }
    }
}
