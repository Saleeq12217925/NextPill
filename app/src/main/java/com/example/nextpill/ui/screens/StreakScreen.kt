package com.example.nextpill.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

@Composable
fun StreakScreen(viewModel: MainViewModel) {
    val streak by viewModel.streakDays.collectAsState()
    val medicines by viewModel.medicines.collectAsState()

    val totalDoses = medicines.sumOf { it.frequency }
    val takenDoses = medicines.sumOf { it.takenDoses }
    val missedMedicines = medicines.sumOf { it.missedDoses }
    
    val progress = if (totalDoses > 0) takenDoses.toFloat() / totalDoses.toFloat() else 0f

    var animationPlayed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animationPlayed = true }
    
    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) progress else 0f,
        animationSpec = tween(1500)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Current Streak", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DarkText)
        Spacer(modifier = Modifier.height(40.dp))
        
        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(CoralGradient[0].copy(alpha = 0.2f), LightBackground))),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(CoralGradient)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83D\uDD25", fontSize = 56.sp)
                    Text(
                        "$streak Days", 
                        fontSize = 32.sp, 
                        fontWeight = FontWeight.ExtraBold,
                        color = SurfaceWhite
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(56.dp))
        
        Text("Today's Progress", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DarkText, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Doses Taken", fontWeight = FontWeight.SemiBold, color = LightText, fontSize = 16.sp)
                    Text("$takenDoses / $totalDoses", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = SoftGreen)
                }
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = animatedProgress,
                    modifier = Modifier.fillMaxWidth().height(12.dp).clip(CircleShape),
                    color = SoftGreen,
                    trackColor = LightBackground
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Missed Doses", fontWeight = FontWeight.SemiBold, color = LightText, fontSize = 16.sp)
                    Text("$missedMedicines", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = RedMissed)
                }
            }
        }
    }
}
