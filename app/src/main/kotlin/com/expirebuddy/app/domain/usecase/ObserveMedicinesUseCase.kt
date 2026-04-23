package com.expirebuddy.app.domain.usecase

import com.expirebuddy.app.data.repository.MedicineRepository
import com.expirebuddy.app.domain.model.Medicine
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMedicinesUseCase @Inject constructor(
    private val repository: MedicineRepository,
) {
    operator fun invoke(): Flow<List<Medicine>> = repository.observeMedicines()
}
