package com.example.nextpill.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.nextpill.data.model.Medicine
import com.example.nextpill.ui.theme.*
import com.example.nextpill.ui.viewmodel.MainViewModel

@Composable
fun MedicinesScreen(viewModel: MainViewModel, onEdit: (Long) -> Unit) {
    val medicines by viewModel.medicines.collectAsState()
    var medicineToDelete by remember { mutableStateOf<Medicine?>(null) }

    // ── Delete Confirmation Dialog ─────────────────────────────────────────────
    medicineToDelete?.let { med ->
        AlertDialog(
            onDismissRequest = { medicineToDelete = null },
            title = { Text("Delete Medicine?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to delete \"${med.name}\"?\n\n" +
                    "All reminders for this medicine will be cancelled. " +
                    "Today's dose history will be archived before deletion.",
                    color = LightText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteMedicine(med)
                        medicineToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedMissed)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { medicineToDelete = null }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(16.dp)
    ) {
        Text(
            "Your Medicines",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DarkText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "${medicines.size} active medicine${if (medicines.size != 1) "s" else ""}",
            fontSize = 14.sp,
            color = LightText
        )
        Spacer(modifier = Modifier.height(20.dp))

        if (medicines.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💊", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No medicines added yet.", color = LightText, fontSize = 16.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(medicines, key = { it.id }) { med ->
                    MedicineCard(
                        medicine = med,
                        onUndoTaken = { viewModel.undoLastTaken(med) },
                        onMarkMissedAsTaken = { viewModel.markMissedAsTaken(med) },
                        onDelete = { medicineToDelete = med },
                        onEdit = { onEdit(med.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun MedicineCard(
    medicine: Medicine,
    onUndoTaken: () -> Unit = {},
    onMarkMissedAsTaken: () -> Unit = {},
    onDelete: () -> Unit = {},
    onEdit: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }

    val statusColor = when (medicine.status) {
        "Taken"     -> SoftGreen
        "Missed"    -> RedMissed
        "AllMissed" -> RedMissed
        "Overdue"   -> Color(0xFFFF9800)
        "Completed" -> DeepIndigo
        else        -> SoftBlue
    }

    val statusEmoji = when (medicine.status) {
        "Taken"     -> "✅"
        "Missed"    -> "❌"
        "AllMissed" -> "❌ All Missed"
        "Overdue"   -> "⚠️"
        "Completed" -> "🏁 Course Completed"
        else        -> "🕒"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .animateContentSize(animationSpec = tween(300)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            // ── Header Row ────────────────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        medicine.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    val durationText = if (medicine.durationDays > 0) {
                        val elapsed = (System.currentTimeMillis() - medicine.startDateMillis) / (1000L * 60 * 60 * 24)
                        val left = (medicine.durationDays - elapsed).coerceAtLeast(0)
                        " • $left days left"
                    } else ""
                    
                    Text(
                        "${medicine.dosage} • ${medicine.frequency}x/day$durationText",
                        fontSize = 13.sp,
                        color = LightText
                    )
                }
                // Edit button
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = "Edit medicine",
                        tint = SoftBlue.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Delete button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        androidx.compose.material.icons.Icons.Filled.Delete,
                        contentDescription = "Delete medicine",
                        tint = RedMissed.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Today's Dose Timeline ─────────────────────────────────────────
            // Shows each scheduled time as a colored slot: Taken / Missed / Upcoming
            val timeSlots = medicine.times.split(",")
            Text(
                "Today's doses",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = LightText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                timeSlots.forEachIndexed { index, time ->
                    val slotStatus = when {
                        index < medicine.takenDoses -> "taken"
                        index < medicine.takenDoses + medicine.missedDoses -> "missed"
                        else -> "upcoming"
                    }
                    val slotColor = when (slotStatus) {
                        "taken"    -> SoftGreen
                        "missed"   -> RedMissed
                        else       -> SoftBlue.copy(alpha = 0.3f)
                    }
                    val slotIcon = when (slotStatus) {
                        "taken"  -> "✅"
                        "missed" -> "❌"
                        else     -> "🕒"
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(slotColor.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(time.trim(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = slotColor)
                        }
                        Text(slotIcon, fontSize = 10.sp)
                    }
                }
            }

            // ── Expanded Details ──────────────────────────────────────────────
            if (expanded) {
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = LightBackground, thickness = 2.dp)
                Spacer(modifier = Modifier.height(16.dp))

                // Purpose
                if (medicine.purpose.isNotBlank()) {
                    InfoRow(label = "Purpose", value = medicine.purpose)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                InfoRow(label = "Instructions", value = medicine.foodInstructions)

                Spacer(modifier = Modifier.height(8.dp))

                // ── How Missed Works — inline explanation ─────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DeepIndigo.copy(alpha = 0.07f))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            "⏱ How Missed is triggered",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepIndigo
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "A dose is auto-marked ❌ Missed if you haven't taken it within " +
                            "4 hours of its scheduled time. Example: dose at 20:00 → " +
                            "missed at 00:00. The app checks every 10 seconds.",
                            fontSize = 11.sp,
                            color = LightText,
                            lineHeight = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Action Buttons ────────────────────────────────────────────
                // 1. Mark Missed as Taken (retroactive)
                if (medicine.missedDoses > 0) {
                    Button(
                        onClick = onMarkMissedAsTaken,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                    ) {
                        Text(
                            "✅ Mark Last Missed as Taken",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Use this if you actually took the dose but forgot to log it before the 4-hour window closed.",
                        fontSize = 11.sp,
                        color = LightText,
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // 2. Undo Taken
                if (medicine.takenDoses > 0) {
                    OutlinedButton(
                        onClick = onUndoTaken,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RedMissed)
                    ) {
                        Text("↩ Undo Last 'Taken'", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Use this if you accidentally tapped 'Mark as Taken'.",
                        fontSize = 11.sp,
                        color = LightText
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text(
            "$label: ",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = DarkText
        )
        Text(value, fontSize = 13.sp, color = LightText)
    }
}
