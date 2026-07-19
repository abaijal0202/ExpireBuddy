package com.expirebuddy.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.expirebuddy.app.presentation.add.AddMedicineScreen
import com.expirebuddy.app.presentation.home.HomeScreen
import com.expirebuddy.app.presentation.scan.GuidedScanResult
import com.expirebuddy.app.presentation.scan.GuidedScanScreen
import com.expirebuddy.app.presentation.scan.ScanScreen
import com.expirebuddy.app.presentation.settings.SettingsScreen
import com.expirebuddy.app.presentation.inventory.InventoryScreen
import com.expirebuddy.app.presentation.prescription.AddPrescriptionScreen

@Composable
fun ExpireBuddyNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onAddPrescription = { navController.navigate(Routes.ADD_PRESCRIPTION) },
                onAddMedicine = { navController.navigate(Routes.ADD) },
                onReviewInventory = { navController.navigate(Routes.INVENTORY) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.INVENTORY) {
            InventoryScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.ADD_PRESCRIPTION) { backStackEntry ->
            AddPrescriptionScreen(
                onDone = { navController.popBackStack() },
                onOpenScan = { navController.navigate(Routes.SCAN_FOR_PRESCRIPTION) },
                ocrTextFromScan = backStackEntry.savedStateHandle[Routes.OCR_SCAN_RESULT_KEY],
                onConsumeOcrText = {
                    backStackEntry.savedStateHandle.remove<String>(Routes.OCR_SCAN_RESULT_KEY)
                },
            )
        }
        composable(Routes.ADD) { backStackEntry ->
            val handle = backStackEntry.savedStateHandle
            val scanName: String? = handle[Routes.SCAN_RESULT_NAME]
            val scanMfg: String? = handle[Routes.SCAN_RESULT_MFG]
            val scanExpiry: String? = handle[Routes.SCAN_RESULT_EXPIRY]
            val scanQuantity: String? = handle[Routes.SCAN_RESULT_QUANTITY]
            val scanUnit: String? = handle[Routes.SCAN_RESULT_UNIT]
            val scanResult =
                if (scanName != null || scanMfg != null || scanExpiry != null || scanQuantity != null) {
                    GuidedScanResult(scanName, scanMfg, scanExpiry, scanQuantity, scanUnit)
                } else {
                    null
                }
            AddMedicineScreen(
                onDone = { navController.popBackStack() },
                onOpenScan = { navController.navigate(Routes.SCAN_FOR_ADD) },
                scanResult = scanResult,
                onConsumeScanResult = {
                    Routes.SCAN_RESULT_KEYS.forEach { key -> handle.remove<String>(key) }
                },
            )
        }
        composable(Routes.SCAN) {
            ScanScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SCAN_FOR_ADD) {
            GuidedScanScreen(
                onBack = { navController.popBackStack() },
                onComplete = { result ->
                    navController.previousBackStackEntry?.savedStateHandle?.let { handle ->
                        result.name?.let { handle[Routes.SCAN_RESULT_NAME] = it }
                        result.mfgYmd?.let { handle[Routes.SCAN_RESULT_MFG] = it }
                        result.expiryYmd?.let { handle[Routes.SCAN_RESULT_EXPIRY] = it }
                        result.quantity?.let { handle[Routes.SCAN_RESULT_QUANTITY] = it }
                        result.unit?.let { handle[Routes.SCAN_RESULT_UNIT] = it }
                    }
                    navController.popBackStack()
                },
            )
        }
        composable(Routes.SCAN_FOR_PRESCRIPTION) {
            ScanScreen(
                onBack = { navController.popBackStack() },
                onUseDetectedText = { text ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(Routes.OCR_SCAN_RESULT_KEY, text)
                    navController.popBackStack()
                },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
