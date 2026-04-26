package com.example.nextpill.ai

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.BlockThreshold
import com.google.ai.client.generativeai.type.HarmCategory
import com.google.ai.client.generativeai.type.SafetySetting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class PrescriptionScanner(private val context: Context) {


    private val GEMINI_API_KEY = com.example.nextpill.BuildConfig.GEMINI_API_KEY

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash", // Using the latest model found in your discovery list!
        apiKey = GEMINI_API_KEY,
        safetySettings = listOf(
            SafetySetting(HarmCategory.HARASSMENT, BlockThreshold.NONE),
            SafetySetting(HarmCategory.HATE_SPEECH, BlockThreshold.NONE),
            SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, BlockThreshold.NONE),
            SafetySetting(HarmCategory.DANGEROUS_CONTENT, BlockThreshold.NONE)
        )
    )

    suspend fun scanPrescription(imageUri: Uri): List<OcrResult> {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Load image as Bitmap
                val inputStream = context.contentResolver.openInputStream(imageUri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                
                if (GEMINI_API_KEY == "YOUR_API_KEY_HERE") {
                    return@withContext listOf(OcrResult("API Key Missing", "Paste key in PrescriptionScanner.kt", 1, 0))
                }

                // 2. Prepare Prompt
                val prompt = """
                    Analyze this medical prescription image. Extract all medicines listed. 
                    For each medicine, provide:
                    1. medicineName: The name of the medicine.
                    2. dosage: The dosage (e.g., 500mg, 1 tablet).
                    3. frequency: How many times per day (as an integer). 
                       - If only one of (morning, noon, night) is mentioned -> 1
                       - If two are mentioned (e.g., morning-noon, noon-night) -> 2
                       - If all three are mentioned (morning-noon-night) -> 3
                       - If a number is directly stated (e.g., 'Twice a day'), use that number.
                    4. durationDays: Number of days the medicine should be taken. If not mentioned, return 0.
                    
                    Return the result ONLY as a clean JSON array of objects. No other text.
                    Example format: [{"medicineName": "Paracetamol", "dosage": "500mg", "frequency": 2, "durationDays": 5}]
                """.trimIndent()

                // 3. Call Gemini
                val response = generativeModel.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    }
                )

                val responseText = response.text ?: return@withContext listOf(OcrResult("Unknown Medicine", "Unknown", 1, 0))
                
                // 4. Parse JSON
                // Clean up markdown markers if present
                val jsonString = responseText.replace("```json", "").replace("```", "").trim()
                val jsonArray = JSONArray(jsonString)
                val results = mutableListOf<OcrResult>()
                
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    results.add(OcrResult(
                        medicineName = obj.optString("medicineName", "Unknown"),
                        dosage = obj.optString("dosage", "1 Pill"),
                        frequency = obj.optInt("frequency", 1),
                        durationDays = obj.optInt("durationDays", 0)
                    ))
                }

                results.ifEmpty { listOf(OcrResult("No medicines found", "N/A", 1, 0)) }
            } catch (e: Exception) {
                e.printStackTrace()
                val errorTitle = "AI Error: ${e.javaClass.simpleName}"
                val errorMessage = "Message: ${e.localizedMessage ?: "No message"}\n\n" +
                        "1. Verify your API Key is correct.\n" +
                        "2. Check if 'Generative Language API' is enabled in AI Studio.\n" +
                        "3. Ensure your internet connection is active."
                listOf(OcrResult(errorTitle, errorMessage, 1, 0))
            }
        }
    }
}

data class OcrResult(
    val medicineName: String,
    val dosage: String,
    val frequency: Int,
    val durationDays: Int
)
