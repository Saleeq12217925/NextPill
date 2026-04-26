package com.example.nextpill.data.local

import androidx.room.*
import com.example.nextpill.data.model.DailyLog
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: DailyLog)

    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun getAllLogs(): Flow<List<DailyLog>>

    /** Returns the last N days of logs for streak/adherence calculation. */
    @Query("SELECT * FROM daily_logs ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentLogs(limit: Int): List<DailyLog>

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    suspend fun getLogForDate(date: String): DailyLog?
}
