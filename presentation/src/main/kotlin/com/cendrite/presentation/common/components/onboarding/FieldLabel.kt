package com.cendrite.presentation.common.components.onboarding

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.theme.CendriteTheme

@Composable
internal fun FieldLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .padding(bottom = 8.dp)
            .clearAndSetSemantics { },
        color = CendriteTheme.colors.fgMuted,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
    )
}
