package com.expirebuddy.app.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.expirebuddy.app.presentation.navigation.ExpireBuddyNavHost

@Composable
fun ExpireBuddyApp() {
    val navController = rememberNavController()
    ExpireBuddyNavHost(navController = navController)
}
