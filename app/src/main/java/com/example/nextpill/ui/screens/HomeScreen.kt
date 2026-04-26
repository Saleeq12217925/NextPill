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
    
    // Animation trigger
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        // Header with Animation
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(tween(800)) + expandVertically(tween(800))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Hello,", fontSize = 16.sp, color = LightText, fontWeight = FontWeight.Medium)
                    Text("Stay Healthy! 👋", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DarkText)
                }
                
                // Debug tool in a more subtle button
                IconButton(
                    onClick = { 
                        val intent = android.content.Intent(context, com.example.nextpill.reminders.ReminderReceiver::class.java).apply {
                            putExtra("MEDICINE_ID", 999L)
                        }
                        context.sendBroadcast(intent)
                    },
                    modifier = Modifier.background(DeepIndigo.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                ) {
                    Text("🔔", fontSize = 18.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        // Summary Cards Row with staggered entrance
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryCard(
                title = "Meds",
                value = medicines.size.toString(),
                gradient = PremiumGradient,
                delay = 200,
                isVisible = isVisible,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = "Adherence",
                value = "${adherence.toInt()}%",
                gradient = StatsGradient,
                delay = 350,
                isVisible = isVisible,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = "Streak",
                value = "$streak",
                gradient = CoralGradient,
                delay = 500,
                isVisible = isVisible,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            "Upcoming Doses", 
            fontSize = 20.sp, 
            fontWeight = FontWeight.Bold, 
            color = DarkText,
            modifier = Modifier.padding(bottom = 16.dp)
        )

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
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(upcomingList.size) { index ->
                    val upcoming = upcomingList[index]
                    
                    // Staggered Entrance Animation for each card
                    var cardVisible by remember { mutableStateOf(false) }
                    LaunchedEffect(isVisible) {
                        if (isVisible) {
                            delay(600L + (index * 150L)) // 150ms delay between items
                            cardVisible = true
                        }
                    }

                    AnimatedVisibility(
                        visible = cardVisible,
                        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { 100 }
                    ) {
                        MedicineDoseCard(upcoming, viewModel)
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✨", fontSize = 60.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("All done for today!", color = LightText, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun SummaryCard(title: String, value: String, gradient: List<androidx.compose.ui.graphics.Color>, delay: Int, isVisible: Boolean, modifier: Modifier = Modifier) {
    var animatedVisible by remember { mutableStateOf(false) }
    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(delay.toLong())
            animatedVisible = true
        }
    }

    AnimatedVisibility(
        visible = animatedVisible,
        enter = fadeIn(tween(500)) + scaleIn(tween(500), initialScale = 0.8f),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(gradient))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SurfaceWhite)
                Text(title, fontSize = 11.sp, color = SurfaceWhite.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MedicineDoseCard(medicine: com.example.nextpill.data.model.Medicine, viewModel: MainViewModel) {
    val timeList = medicine.times.split(",")
    val currentDose = medicine.takenDoses + medicine.missedDoses
    val nextTime = if (currentDose < timeList.size) timeList[currentDose] else timeList.last()
    
    val parts = nextTime.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: 0
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

    val scheduledToday = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, hour)
        set(java.util.Calendar.MINUTE, minute)
        set(java.util.Calendar.SECOND, 0)
    }
    val diffHours = (System.currentTimeMillis() - scheduledToday.timeInMillis) / (1000.0 * 60.0 * 60.0)

    val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
    val alreadyResetToday = medicine.lastResetDate == todayStr

    val scheduledYesterday = (scheduledToday.clone() as java.util.Calendar).apply {
        add(java.util.Calendar.DAY_OF_YEAR, -1)
    }
    val yesterdayDiffHours = (System.currentTimeMillis() - scheduledYesterday.timeInMillis) / (1000.0 * 60.0 * 60.0)

    val isTooEarly = if (alreadyResetToday) diffHours < -2.0 else diffHours < -2.0 && yesterdayDiffHours <= 0.0
    val isTooLate = if (alreadyResetToday) diffHours > 4.0 else diffHours > 4.0 || (diffHours < 0.0 && yesterdayDiffHours > 4.0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Indicator
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(DeepIndigo.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("💊", fontSize = 24.sp)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(medicine.name, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = DarkText)
                Text("${medicine.dosage} • $nextTime", color = LightText, fontSize = 14.sp)
                
                if (isTooLate) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(color = RedMissed.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                        Text("⏰ Time window passed", color = RedMissed, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                } else if (isTooEarly) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(color = LightText.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                        Text("⏳ Locked until ${String.format("%02d", hour - 2)}:00", color = LightText, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                } else if (medicine.status == "Overdue") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(color = RedMissed.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                        Text("⚠️ Missed Reminder!", color = RedMissed, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
            }
            
            // Action Button
            Button(
                onClick = { viewModel.markAsTaken(medicine) },
                enabled = !isTooEarly && !isTooLate,
                modifier = Modifier.height(44.dp).width(110.dp),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (medicine.status == "Overdue") RedMissed else SoftGreen,
                    disabledContainerColor = LightBackground
                )
            ) {
                Text(if (isTooEarly) "Locked" else if (isTooLate) "Missed" else "Take", fontWeight = FontWeight.Bold)
            }
        }
    }
}
