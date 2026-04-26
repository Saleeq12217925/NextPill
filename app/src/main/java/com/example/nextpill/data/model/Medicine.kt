package com.example.nextpill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val frequency: Int,
    val times: String, // Comma separated list of times, e.g. "08:00,20:00"
    val takenDoses: Int = 0,  // TODAY's taken doses — resets each day
    val missedDoses: Int = 0, // TODAY's missed doses — resets each day
    val isTaken: Boolean = false,
    val status: String = "Upcoming", // "Taken", "Missed", "Upcoming"
    val purpose: String = "",
    val foodInstructions: String = "Take after food",
    val lastResetDate: String = "", // e.g. "2026-04-27" — used to detect day change for reset
    val durationDays: Int = 0, // 0 means indefinite
    val startDateMillis: Long = System.currentTimeMillis()
)
