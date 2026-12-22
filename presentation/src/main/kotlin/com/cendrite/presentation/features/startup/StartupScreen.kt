package com.cendrite.presentation.features.startup

import androidx.compose.runtime.Composable
import com.cendrite.presentation.common.components.loading.LoadingScreen

@Composable
fun StartupScreen(onFinished: () -> Unit) {
    LoadingScreen(label = "Loading", onSettled = onFinished)
}
