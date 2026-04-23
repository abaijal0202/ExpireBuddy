package com.expirebuddy.app.domain.usecase

import com.expirebuddy.app.data.repository.MedicineRepository
import javax.inject.Inject

class DeleteMedicineUseCase @Inject constructor(
    private val repository: MedicineRepository,
) {
    suspend operator fun invoke(id: Long) {
        repository.delete(id)
    }
}
