package com.cendrite.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.cendrite.presentation.common.theme.CendriteTheme
import com.cendrite.presentation.navigation.CendriteNavigation

@Composable
fun CendriteApp() {
    CendriteTheme {
        Box(
            Modifier
                .fillMaxSize()
                .background(CendriteTheme.colors.canvas),
        ) {
            CendriteNavigation()
        }
    }
}
