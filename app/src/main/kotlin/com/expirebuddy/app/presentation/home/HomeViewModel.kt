package com.expirebuddy.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expirebuddy.app.domain.model.Medicine
import com.expirebuddy.app.domain.model.Prescription
import com.expirebuddy.app.domain.usecase.DeleteMedicineUseCase
import com.expirebuddy.app.domain.usecase.DeletePrescriptionUseCase
import com.expirebuddy.app.domain.usecase.ObserveMedicinesUseCase
import com.expirebuddy.app.domain.usecase.ObservePrescriptionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeMedicinesUseCase: ObserveMedicinesUseCase,
    observePrescriptionsUseCase: ObservePrescriptionsUseCase,
    private val deleteMedicineUseCase: DeleteMedicineUseCase,
    private val deletePrescriptionUseCase: DeletePrescriptionUseCase,
) : ViewModel() {
    val medicines: StateFlow<List<Medicine>> =
        observeMedicinesUseCase()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )

    val prescriptions: StateFlow<List<Prescription>> =
        observePrescriptionsUseCase()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )

    fun deleteMedicine(id: Long) {
        viewModelScope.launch {
            deleteMedicineUseCase(id)
        }
    }

    fun deletePrescription(id: Long) {
        viewModelScope.launch {
            deletePrescriptionUseCase(id)
        }
    }
}
