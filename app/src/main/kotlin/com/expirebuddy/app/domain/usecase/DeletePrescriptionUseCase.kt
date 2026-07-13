package com.expirebuddy.app.domain.usecase

import com.expirebuddy.app.data.repository.PrescriptionRepository
import javax.inject.Inject

class DeletePrescriptionUseCase @Inject constructor(
    private val repository: PrescriptionRepository,
) {
    suspend operator fun invoke(id: Long) {
        repository.delete(id)
    }
}
