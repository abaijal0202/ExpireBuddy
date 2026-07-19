package com.expirebuddy.app.presentation.navigation

object Routes {
    const val HOME = "home"
    const val ADD = "add"
    const val SCAN = "scan"
    const val SCAN_FOR_ADD = "scan_for_add"
    const val SETTINGS = "settings"
    const val INVENTORY = "inventory"
    const val ADD_PRESCRIPTION = "add_prescription"
    const val SCAN_FOR_PRESCRIPTION = "scan_for_prescription"
    const val OCR_SCAN_RESULT_KEY = "ocr_scan_result"

    // Structured results returned by the guided label scanner.
    const val SCAN_RESULT_NAME = "scan_result_name"
    const val SCAN_RESULT_MFG = "scan_result_mfg"
    const val SCAN_RESULT_EXPIRY = "scan_result_expiry"
    const val SCAN_RESULT_QUANTITY = "scan_result_quantity"
    const val SCAN_RESULT_UNIT = "scan_result_unit"

    val SCAN_RESULT_KEYS = listOf(
        SCAN_RESULT_NAME,
        SCAN_RESULT_MFG,
        SCAN_RESULT_EXPIRY,
        SCAN_RESULT_QUANTITY,
        SCAN_RESULT_UNIT,
    )
}
