package com.example.nextpill.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextpill.data.model.Medicine
import com.example.nextpill.ui.theme.SoftBlue
import com.example.nextpill.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMedicineScreen(viewModel: MainViewModel, medicineId: Long?, onNavigateBack: () -> Unit) {
    val medicines by viewModel.medicines.collectAsState()
    val medicine = remember(medicineId, medicines) { 
        medicines.find { it.id == medicineId } 
    }

    if (medicine == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var name by remember { mutableStateOf(medicine.name) }
    var dosage by remember { mutableStateOf(medicine.dosage) }
    var frequency by remember { mutableStateOf(medicine.frequency) }
    var durationDays by remember { mutableStateOf(medicine.durationDays) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Medicine") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Medicine Details", fontWeight = FontWeight.SemiBold, color = SoftBlue)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Medicine Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dosage,
                            onValueChange = { dosage = it },
                            label = { Text("Dosage") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = frequency.toString(),
                            onValueChange = { newFreq ->
                                val digit = newFreq.filter { it.isDigit() }.lastOrNull()?.toString()?.toIntOrNull()
                                frequency = digit?.coerceIn(1, 3) ?: 1
                            },
                            label = { Text("Times/Day") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = if (durationDays == 0) "" else durationDays.toString(),
                        onValueChange = { durationDays = it.toIntOrNull() ?: 0 },
                        label = { Text("Duration (days)") },
                        placeholder = { Text("Indefinite") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val timesDb = when (frequency) {
                        1 -> "08:00"
                        2 -> "08:00,20:00"
                        3 -> "08:00,14:00,20:00"
                        else -> "08:00"
                    }
                    viewModel.updateMedicine(
                        medicine.copy(
                            name = name,
                            dosage = dosage,
                            frequency = frequency,
                            times = timesDb,
                            durationDays = durationDays
                        )
                    )
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Update Medicine", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
