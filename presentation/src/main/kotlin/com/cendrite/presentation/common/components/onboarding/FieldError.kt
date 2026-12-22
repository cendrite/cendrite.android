package com.cendrite.presentation.common.components.onboarding

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.theme.CendriteTheme

@Composable
internal fun FieldError(message: String?) {
    if (message == null) return

    Text(
        text = message,
        modifier = Modifier
            .padding(top = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Assertive },
        color = CendriteTheme.colors.dangerFg,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
}
