package com.example.nextpill.data.repository

import com.example.nextpill.data.local.MedicineDao
import com.example.nextpill.data.model.Medicine
import kotlinx.coroutines.flow.Flow

class MedicineRepository(private val medicineDao: MedicineDao) {
    
    val allMedicines: Flow<List<Medicine>> = medicineDao.getAllMedicines()

    suspend fun insert(medicine: Medicine): Long {
        return medicineDao.insertMedicine(medicine)
    }

    suspend fun update(medicine: Medicine) {
        medicineDao.updateMedicine(medicine)
    }
    
    suspend fun delete(medicine: Medicine) {
        medicineDao.deleteMedicine(medicine)
    }
}
