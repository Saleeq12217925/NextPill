package com.example.nextpill.data.model

object PredefinedMedicineInfo {
    private val medicineData = mapOf(
        "paracetamol" to "Fever and mild pain",
        "metformin" to "Diabetes",
        "amoxicillin" to "Bacterial infections",
        "ibuprofen" to "Pain, fever, inflammation",
        "omeprazole" to "Acid reflux, ulcers",
        "losartan" to "High blood pressure",
        "atorvastatin" to "High cholesterol",
        "azithromycin" to "Bacterial infections",
        "cetirizine" to "Allergies",
        "aspirin" to "Pain, inflammation, fever"
    )

    fun getPurpose(medicineName: String): String {
        val key = medicineName.lowercase().trim()
        for ((med, purpose) in medicineData) {
            if (key.contains(med)) {
                return purpose
            }
        }
        return "General treatment"
    }
}
