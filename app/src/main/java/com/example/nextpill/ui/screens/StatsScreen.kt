package com.example.nextpill.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextpill.ui.theme.*
import com.example.nextpill.ui.viewmodel.MainViewModel

@Composable
fun StatsScreen(viewModel: MainViewModel) {
    val todayAdherence by viewModel.todayAdherence.collectAsState()
    val overallAdherence by viewModel.overallAdherence.collectAsState()
    val streak by viewModel.streakDays.collectAsState()
    val medicines by viewModel.medicines.collectAsState()

    // Animate progress bars
    val animatedToday by animateFloatAsState(
        targetValue = todayAdherence / 100f,
        animationSpec = tween(durationMillis = 800),
        label = "todayProgress"
    )
    val animatedOverall by animateFloatAsState(
        targetValue = overallAdherence / 100f,
        animationSpec = tween(durationMillis = 1000),
        label = "overallProgress"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp)
    ) {
        item {
            Column {
                Text("Your Health Stats", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DarkText)
                Text("Track your consistency over time", fontSize = 14.sp, color = LightText)
            }
        }

        // ── Today's Progress ─────────────────────────────────────────────────────
        item {
            AdherenceCard(
                title = "Today's Progress",
                subtitle = "Total doses taken today",
                percentage = todayAdherence,
                animatedProgress = animatedToday,
                gradient = StatsGradient,
                note = "Resets at midnight"
            )
        }

        // ── Overall Adherence ─────────────────────────────────────────────────────
        item {
            AdherenceCard(
                title = "All-Time Accuracy",
                subtitle = "Total taken vs total scheduled",
                percentage = overallAdherence,
                animatedProgress = animatedOverall,
                gradient = SuccessGradient,
                note = "Calculated across history"
            )
        }

        // ── Streak ────────────────────────────────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(CoralGradient)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🔥", fontSize = 28.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Current Streak", fontSize = 14.sp, color = LightText, fontWeight = FontWeight.Medium)
                        Text(
                            "$streak Days",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkText
                        )
                    }
                }
            }
        }

        // ── How Adherence Is Calculated ───────────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DeepIndigo.copy(alpha = 0.05f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "📊 Scoring Logic",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepIndigo
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    AdherenceExplainRow(
                        icon = "📅",
                        label = "Dose-Based Tracking",
                        desc = "Every pill counts. Taking 1 out of 3 scheduled doses shows 33% progress immediately."
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AdherenceExplainRow(
                        icon = "📉",
                        label = "Overall Adherence",
                        desc = "The cumulative accuracy of your entire medication history."
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AdherenceExplainRow(
                        icon = "🔥",
                        label = "Streak Requirement",
                        desc = "You must take 100% of your daily doses to maintain a streak."
                    )
                }
            }
        }

        // ── Active Medicines Summary ──────────────────────────────────────────────
        if (medicines.isNotEmpty()) {
            item {
                Text(
                    "Today's Medicines",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )
            }
            items(medicines) { med ->
                val color = when (med.status) {
                    "Taken" -> SoftGreen
                    "Missed" -> MaterialTheme.colorScheme.error
                    "Overdue" -> Color(0xFFFF9800)
                    else -> SoftBlue
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceWhite)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(med.name, fontWeight = FontWeight.SemiBold, color = DarkText)
                        Text(
                            "${med.takenDoses}/${med.frequency} doses today",
                            fontSize = 13.sp,
                            color = LightText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(color.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            med.status,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdherenceCard(
    title: String,
    subtitle: String,
    percentage: Float,
    animatedProgress: Float,
    gradient: List<Color>,
    note: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Text(subtitle, fontSize = 13.sp, color = LightText)
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "${percentage.toInt()}%",
                    fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = gradient.first()
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "adherence",
                    fontSize = 14.sp,
                    color = LightText,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(gradient.first().copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.horizontalGradient(gradient))
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("ℹ️ $note", fontSize = 11.sp, color = LightText)
        }
    }
}

@Composable
private fun AdherenceExplainRow(icon: String, label: String, desc: String) {
    Row {
        Text(icon, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DeepIndigo)
            Text(desc, fontSize = 12.sp, color = LightText, lineHeight = 16.sp)
        }
    }
}
