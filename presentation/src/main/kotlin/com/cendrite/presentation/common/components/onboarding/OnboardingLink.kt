package com.cendrite.presentation.common.components.onboarding

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.theme.CendriteTheme

@Composable
internal fun OnboardingLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier) {
        Text(
            text = text,
            color = CendriteTheme.colors.fgSubtle,
            fontSize = 14.sp,
            textDecoration = TextDecoration.Underline,
        )
    }
}
