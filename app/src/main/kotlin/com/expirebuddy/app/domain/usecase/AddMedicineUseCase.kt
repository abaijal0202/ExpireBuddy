package com.expirebuddy.app.domain.usecase

import com.expirebuddy.app.data.repository.MedicineRepository
import com.expirebuddy.app.domain.model.Medicine
import javax.inject.Inject

class AddMedicineUseCase @Inject constructor(
    private val repository: MedicineRepository,
) {
    suspend operator fun invoke(medicine: Medicine): Long = repository.addOrUpdate(medicine)
}
