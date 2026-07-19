package com.expirebuddy.app.presentation.add

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.expirebuddy.app.presentation.scan.GuidedScanResult
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicineScreen(
    onDone: () -> Unit,
    onOpenScan: () -> Unit,
    scanResult: GuidedScanResult?,
    onConsumeScanResult: () -> Unit,
    viewModel: AddMedicineViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("") }
    var brand by rememberSaveable { mutableStateOf("") }
    var batch by rememberSaveable { mutableStateOf("") }
    var expiry by rememberSaveable { mutableStateOf("") }
    var mfg by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("1") }
    var unit by rememberSaveable { mutableStateOf("tablets") }
    var patientName by rememberSaveable { mutableStateOf("") }
    var dosageDetails by rememberSaveable { mutableStateOf("") }
    var prescriptionUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var reminderTimes by rememberSaveable { mutableStateOf(emptyList<String>()) }

    val context = LocalContext.current
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { prescriptionUriString = it.toString() } }
    )
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(state.saved) {
        if (state.saved) onDone()
    }

    LaunchedEffect(scanResult) {
        val result = scanResult ?: return@LaunchedEffect
        if (name.isBlank() && !result.name.isNullOrBlank()) {
            name = result.name
        }
        if (mfg.isBlank() && !result.mfgYmd.isNullOrBlank()) {
            mfg = result.mfgYmd
        }
        if (expiry.isBlank() && !result.expiryYmd.isNullOrBlank()) {
            expiry = result.expiryYmd
        }
        if (!result.quantity.isNullOrBlank() && (quantity.isBlank() || quantity == "1")) {
            quantity = result.quantity
        }
        if (!result.unit.isNullOrBlank() && unit == "tablets") {
            unit = result.unit
        }
        onConsumeScanResult()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add medicine") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenScan) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = "Scan label")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            state.errorMessage?.let { msg ->
                Text(text = msg, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Button(
                onClick = onOpenScan,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Scan label to prefill")
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("Brand (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = batch,
                onValueChange = { batch = it },
                label = { Text("Batch (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = expiry,
                onValueChange = { expiry = it },
                label = { Text("Expiry (yyyy-MM-dd)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("2026-12-31") },
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = mfg,
                onValueChange = { mfg = it },
                label = { Text("Mfg date (yyyy-MM-dd, optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("2025-01-01") },
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it.filter { ch -> ch.isDigit() } },
                label = { Text("Quantity") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = unit,
                onValueChange = { unit = it },
                label = { Text("Unit") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = patientName,
                onValueChange = { patientName = it },
                label = { Text("Patient Name (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = dosageDetails,
                onValueChange = { dosageDetails = it },
                label = { Text("Dosage Details (e.g. 1 pill after meal)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Prescription Image", style = MaterialTheme.typography.titleMedium)
            if (prescriptionUriString != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AsyncImage(
                        model = prescriptionUriString,
                        contentDescription = "Prescription",
                        modifier = Modifier.size(100.dp)
                    )
                    IconButton(onClick = { prescriptionUriString = null }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove")
                    }
                }
            } else {
                Button(onClick = {
                    imagePickerLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }) {
                    Text("Upload Prescription")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Reminder Times", style = MaterialTheme.typography.titleMedium)
            reminderTimes.forEach { time ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(time)
                    IconButton(onClick = { reminderTimes = reminderTimes - time }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove")
                    }
                }
            }
            Button(onClick = {
                val cal = Calendar.getInstance()
                TimePickerDialog(
                    context,
                    { _, hour, min ->
                        val formatted = String.format("%02d:%02d", hour, min)
                        if (!reminderTimes.contains(formatted)) {
                            reminderTimes = reminderTimes + formatted
                        }
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    true
                ).show()
            }) {
                Text("Add Reminder Time")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    viewModel.save(
                        name = name,
                        brand = brand,
                        batch = batch,
                        expiryYmd = expiry,
                        mfgYmd = mfg,
                        quantityText = quantity,
                        unit = unit,
                        patientName = patientName,
                        dosageDetails = dosageDetails,
                        prescriptionUri = prescriptionUriString,
                        reminderTimes = reminderTimes,
                    )
                },
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (state.saving) "Saving…" else "Save")
            }
        }
    }
}
