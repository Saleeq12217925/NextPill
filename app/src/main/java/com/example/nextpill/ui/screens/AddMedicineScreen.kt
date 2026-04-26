package com.example.nextpill.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextpill.ai.OcrResult
import com.example.nextpill.ai.PrescriptionScanner
import com.example.nextpill.data.model.Medicine
import com.example.nextpill.data.model.PredefinedMedicineInfo
import com.example.nextpill.ui.theme.SoftBlue
import com.example.nextpill.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicineScreen(viewModel: MainViewModel, onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scanner = remember { PrescriptionScanner(context) }

    var draftMedicines by remember { mutableStateOf(listOf(OcrResult("", "", 1, 0))) }
    var isScanning by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            isScanning = true
            coroutineScope.launch {
                val results = scanner.scanPrescription(uri)
                if (results.isNotEmpty()) {
                    draftMedicines = results
                }
                isScanning = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Medicine") },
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
            // ── AI Scan Button ───────────────────────────────────────────────
            Button(
                onClick = { imagePicker.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = SoftBlue),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Scanning AI...")
                } else {
                    Text("Scan Prescription (AI OCR)", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Medicine Cards ───────────────────────────────────────────────
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(draftMedicines) { index, draft ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Medicine ${index + 1}",
                                fontWeight = FontWeight.SemiBold,
                                color = SoftBlue
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // Name
                            OutlinedTextField(
                                value = draft.medicineName,
                                onValueChange = { newName ->
                                    val newList = draftMedicines.toMutableList()
                                    newList[index] = draft.copy(medicineName = newName)
                                    draftMedicines = newList
                                },
                                label = { Text("Medicine Name") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // Dosage + Times/Day row
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = if (draft.dosage == "null") "" else draft.dosage,
                                    onValueChange = { newDosage ->
                                        val newList = draftMedicines.toMutableList()
                                        newList[index] = draft.copy(dosage = newDosage)
                                        draftMedicines = newList
                                    },
                                    label = { Text("Dosage") },
                                    placeholder = { Text("e.g. 500mg") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = draft.frequency.toString(),
                                    onValueChange = { newFreq ->
                                        // Take only the last digit typed to avoid "12", "13" etc.
                                        val digit = newFreq.filter { it.isDigit() }.lastOrNull()?.toString()?.toIntOrNull()
                                        val freqInt = digit?.coerceIn(1, 3) ?: 1
                                        
                                        val newList = draftMedicines.toMutableList()
                                        newList[index] = draft.copy(frequency = freqInt)
                                        draftMedicines = newList
                                    },
                                    label = { Text("Times/Day") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // ── Duration (Days) field ────────────────────────
                            OutlinedTextField(
                                value = if (draft.durationDays == 0) "" else draft.durationDays.toString(),
                                onValueChange = { newDays ->
                                    val days = newDays.toIntOrNull() ?: 0
                                    val newList = draftMedicines.toMutableList()
                                    newList[index] = draft.copy(durationDays = days)
                                    draftMedicines = newList
                                },
                                label = { Text("Duration (days)") },
                                placeholder = { Text("Leave blank = indefinite") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                supportingText = {
                                    val days = draft.durationDays
                                    if (days > 0) {
                                        val cal = java.util.Calendar.getInstance()
                                        cal.add(java.util.Calendar.DAY_OF_YEAR, days)
                                        val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
                                        Text("Medicine runs for $days day${if (days > 1) "s" else ""} → ends ${sdf.format(cal.time)}")
                                    } else {
                                        Text("Indefinite — runs until you delete it")
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Reminder preview
                            val times = when (draft.frequency) {
                                1 -> "08:00 AM"
                                2 -> "08:00 AM, 08:00 PM"
                                3 -> "08:00 AM, 02:00 PM, 08:00 PM"
                                else -> "08:00 AM"
                            }
                            Text(
                                "⏰ Reminders: $times",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    TextButton(onClick = {
                        draftMedicines = draftMedicines + OcrResult("", "", 1, 0)
                    }) {
                        Text("+ Add another medicine manually")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Save Button ──────────────────────────────────────────────────
            Button(
                onClick = {
                    draftMedicines.forEach { draft ->
                        if (draft.medicineName.isNotBlank()) {
                            val timesDb = when (draft.frequency) {
                                1 -> "08:00"
                                2 -> "08:00,20:00"
                                3 -> "08:00,14:00,20:00"
                                else -> "08:00"
                            }
                            val purpose = PredefinedMedicineInfo.getPurpose(draft.medicineName)
                            // Sanitise dosage — never save "null" string
                            val cleanDosage = draft.dosage
                                .trim()
                                .let { if (it.isBlank() || it.lowercase() == "null") "N/A" else it }

                            val med = Medicine(
                                name = draft.medicineName.trim(),
                                dosage = cleanDosage,
                                frequency = draft.frequency,
                                times = timesDb,
                                purpose = purpose,
                                durationDays = draft.durationDays,
                                startDateMillis = System.currentTimeMillis()
                            )
                            viewModel.addMedicine(med)
                        }
                    }
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save All Medicines", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
