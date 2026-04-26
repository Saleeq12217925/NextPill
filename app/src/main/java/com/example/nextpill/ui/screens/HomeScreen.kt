package com.example.nextpill.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextpill.ui.theme.*
import com.example.nextpill.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val medicines by viewModel.medicines.collectAsState()
    val adherence by viewModel.adherencePercentage.collectAsState()
    val streak by viewModel.streakDays.collectAsState()
    
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isVisible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(20.dp)
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(animationSpec = tween(500)) + slideInVertically(initialOffsetY = { -50 }, animationSpec = tween(500))
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Good morning, User 👋", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)
                    TextButton(onClick = { 
                        val intent = android.content.Intent(context, com.example.nextpill.reminders.ReminderReceiver::class.java).apply {
                            putExtra("MEDICINE_ID", 999L)
                        }
                        context.sendBroadcast(intent)
                    }) {
                        Text("Test Notification", fontSize = 12.sp, color = DeepIndigo)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                
                // Summary Cards Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard(
                        title = "Active Meds",
                        value = medicines.size.toString(),
                        gradient = PremiumGradient,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Adherence",
                        value = "${adherence.toInt()}%",
                        gradient = listOf(SoftGreen, SoftGreen.copy(alpha = 0.7f)),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Streak \uD83D\uDD25",
                        value = "$streak Days",
                        gradient = CoralGradient,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(animationSpec = tween(700, delayMillis = 200)) + slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(700, delayMillis = 200))
        ) {
            Text("Next Dose", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = DarkText)
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        val upcomingList = medicines
            .filter {
                (it.status == "Upcoming" || it.status == "Overdue") &&
                it.status != "Completed" &&
                (it.takenDoses + it.missedDoses) < it.frequency
            }
            .sortedBy {
                val timeList = it.times.split(",")
                val currentDose = it.takenDoses + it.missedDoses
                if (currentDose < timeList.size) timeList[currentDose] else "23:59"
            }

        if (upcomingList.isNotEmpty()) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.weight(1f)) {
                items(upcomingList) { upcoming ->
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(animationSpec = tween(600, delayMillis = 400)) + slideInVertically(initialOffsetY = { 100 }, animationSpec = tween(600, delayMillis = 400))
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Text(upcoming.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DeepIndigo)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Dosage: ${upcoming.dosage}", color = LightText, fontWeight = FontWeight.Medium)
                                
                                val timeList = upcoming.times.split(",")
                                val currentDose = upcoming.takenDoses + upcoming.missedDoses
                                val nextTime = if (currentDose < timeList.size) timeList[currentDose] else timeList.last()
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.background(DeepIndigo.copy(alpha = 0.1f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text("🕒 $nextTime", color = DeepIndigo, fontWeight = FontWeight.Bold)
                                }
                                
                                val parts = nextTime.split(":")
                                val hour = parts.getOrNull(0)?.toIntOrNull() ?: 0
                                val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

                                val scheduledToday = java.util.Calendar.getInstance().apply {
                                    set(java.util.Calendar.HOUR_OF_DAY, hour)
                                    set(java.util.Calendar.MINUTE, minute)
                                    set(java.util.Calendar.SECOND, 0)
                                }
                                val diffHours = (System.currentTimeMillis() - scheduledToday.timeInMillis) / (1000.0 * 60.0 * 60.0)

                                // ── MIDNIGHT FIX ───────────────────────────────────────────────────────
                                val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                                val alreadyResetToday = upcoming.lastResetDate == todayStr

                                val scheduledYesterday = (scheduledToday.clone() as java.util.Calendar).apply {
                                    add(java.util.Calendar.DAY_OF_YEAR, -1)
                                }
                                val yesterdayDiffHours = (System.currentTimeMillis() - scheduledYesterday.timeInMillis) / (1000.0 * 60.0 * 60.0)

                                // If already reset today, we ignore yesterday's time slots entirely.
                                val isTooEarly = if (alreadyResetToday) {
                                    diffHours < -2.0
                                } else {
                                    diffHours < -2.0 && yesterdayDiffHours <= 0.0
                                }

                                val isTooLate = if (alreadyResetToday) {
                                    diffHours > 4.0
                                } else {
                                    diffHours > 4.0 || (diffHours < 0.0 && yesterdayDiffHours > 4.0)
                                }
                                // ── END MIDNIGHT FIX ───────────────────────────────────────────────────
                                
                                if (isTooLate) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("⏰ Too Late! This dose window has passed.", color = MaterialTheme.colorScheme.error, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                } else if (isTooEarly) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("⏳ Too early! You can take this at ${String.format("%02d", hour - 2)}:00.", color = LightText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                } else if (upcoming.status == "Overdue") {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("⚠️ Missed Reminder! You can still mark this as taken.", color = MaterialTheme.colorScheme.error, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                }
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = { if (!isTooEarly && !isTooLate) viewModel.markAsTaken(upcoming) },
                                    enabled = !isTooEarly && !isTooLate,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            isTooLate -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                                            isTooEarly -> LightBackground
                                            else -> SoftGreen
                                        },
                                        disabledContainerColor = when {
                                            isTooLate -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                            else -> LightBackground
                                        }
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text(
                                        when {
                                            isTooLate -> "Too Late"
                                            isTooEarly -> "Locked"
                                            else -> "Mark as Taken"
                                        },
                                        fontSize = 16.sp, fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(animationSpec = tween(600, delayMillis = 400))
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🎉", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("All caught up for now!", color = LightText, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCard(title: String, value: String, gradient: List<androidx.compose.ui.graphics.Color>, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(gradient))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = SurfaceWhite)
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, fontSize = 12.sp, color = SurfaceWhite.copy(alpha = 0.9f), fontWeight = FontWeight.SemiBold)
        }
    }
}
