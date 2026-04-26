package com.example.nextpill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey val date: String, // e.g. "2026-04-23"
    val totalDoses: Int,
    val takenDoses: Int,
    val missedDoses: Int,
    val isStreakDay: Boolean // True if takenDoses == totalDoses and totalDoses > 0
)
