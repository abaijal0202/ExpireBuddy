package com.expirebuddy.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.expirebuddy.app.presentation.add.AddMedicineScreen
import com.expirebuddy.app.presentation.home.HomeScreen
import com.expirebuddy.app.presentation.scan.ScanScreen
import com.expirebuddy.app.presentation.settings.SettingsScreen

@Composable
fun ExpireBuddyNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onAddMedicine = { navController.navigate(Routes.ADD) },
                onOpenScan = { navController.navigate(Routes.SCAN) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.ADD) { backStackEntry ->
            AddMedicineScreen(
                onDone = { navController.popBackStack() },
                onOpenScan = { navController.navigate(Routes.SCAN_FOR_ADD) },
                ocrTextFromScan = backStackEntry.savedStateHandle[Routes.OCR_SCAN_RESULT_KEY],
                onConsumeOcrText = {
                    backStackEntry.savedStateHandle.remove<String>(Routes.OCR_SCAN_RESULT_KEY)
                },
            )
        }
        composable(Routes.SCAN) {
            ScanScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SCAN_FOR_ADD) {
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
