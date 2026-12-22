package com.cendrite.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cendrite.presentation.features.startup.StartupScreen

@Composable
fun CendriteNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = StartupRoute) {
        composable<StartupRoute> { StartupScreen(onFinished = {}) }
    }
}
