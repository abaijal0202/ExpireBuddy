package com.expirebuddy.app.presentation.inventory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expirebuddy.app.domain.model.Medicine
import com.expirebuddy.app.domain.model.Prescription
import com.expirebuddy.app.presentation.home.HomeViewModel
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    onBack: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val medicines by viewModel.medicines.collectAsStateWithLifecycle()
    val prescriptions by viewModel.prescriptions.collectAsStateWithLifecycle()
    val dateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventory") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (medicines.isEmpty() && prescriptions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "No medicines yet. Add a medicine or prescription from the home screen.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (medicines.isNotEmpty()) {
                    item(key = "medicines_header") {
                        Text("Medicines", style = MaterialTheme.typography.titleMedium)
                    }
                    items(medicines, key = { "medicine_${it.id}" }) { medicine ->
                        MedicineRow(
                            medicine = medicine,
                            expiryLabel = dateFormat.format(Date(medicine.expiryDateMillis)),
                            onDelete = { viewModel.deleteMedicine(medicine.id) },
                        )
                    }
                }
                if (prescriptions.isNotEmpty()) {
                    item(key = "prescriptions_header") {
                        Text("Prescriptions", style = MaterialTheme.typography.titleMedium)
                    }
                    items(prescriptions, key = { "prescription_${it.id}" }) { prescription ->
                        PrescriptionRow(
                            prescription = prescription,
                            createdLabel = dateFormat.format(Date(prescription.createdAtMillis)),
                            onDelete = { viewModel.deletePrescription(prescription.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MedicineRow(
    medicine: Medicine,
    expiryLabel: String,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(medicine.name, style = MaterialTheme.typography.titleMedium)
            if (medicine.brand.isNotBlank()) {
                Text(medicine.brand, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                text = "Expires: $expiryLabel · ${medicine.quantity} ${medicine.unit}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Remove")
            }
        }
    }
}

@Composable
private fun PrescriptionRow(
    prescription: Prescription,
    createdLabel: String,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                prescription.patientName ?: prescription.medicine ?: "Prescription",
                style = MaterialTheme.typography.titleMedium,
            )
            if (!prescription.problem.isNullOrBlank()) {
                Text("Problem: ${prescription.problem}", style = MaterialTheme.typography.bodyMedium)
            }
            if (!prescription.medicine.isNullOrBlank()) {
                Text("Medicine: ${prescription.medicine}", style = MaterialTheme.typography.bodyMedium)
            }
            if (!prescription.dosage.isNullOrBlank() || !prescription.days.isNullOrBlank()) {
                Text(
                    "Dosage: ${prescription.dosage.orEmpty()} · Days: ${prescription.days.orEmpty()}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                text = "Added: $createdLabel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Remove")
            }
        }
    }
}
