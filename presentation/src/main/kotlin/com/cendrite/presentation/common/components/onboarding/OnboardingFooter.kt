package com.cendrite.presentation.common.components.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.theme.CendriteTheme

@Composable
internal fun OnboardingFooter(text: String, links: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = text, color = CendriteTheme.colors.fgSubtle, fontSize = 14.sp)
        links()
    }
}
