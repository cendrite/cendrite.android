package com.cendrite.presentation.common.components.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.theme.CendriteTheme
import com.cendrite.presentation.common.theme.Inter

@Composable
internal fun OnboardingField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    number: Int? = null,
    placeholder: String = "",
    invalid: Boolean = false,
    monospace: Boolean = false,
    letterSpacing: TextUnit = 0.sp,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val colors = CendriteTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val textStyle = TextStyle(
        color = colors.fg,
        fontFamily = if (monospace) FontFamily.Monospace else Inter,
        fontSize = 15.sp,
        letterSpacing = letterSpacing,
    )
    val borderColor = when {
        invalid -> colors.danger
        focused -> colors.fgSubtle
        else -> colors.lineStrong
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = label
                if (invalid) error("Invalid")
            },
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(colors.fg),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .background(colors.canvas, RoundedCornerShape(6.dp))
                    .border(1.dp, borderColor, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (number != null) WordNumber(number)
                Box {
                    if (value.isEmpty()) Text(text = placeholder, style = textStyle.copy(color = colors.fgFaint))
                    innerTextField()
                }
            }
        },
    )
}

@Composable
internal fun WordNumber(number: Int) {
    Text(
        text = number.toString(),
        modifier = Modifier
            .padding(end = 10.dp)
            .widthIn(min = 18.dp),
        color = CendriteTheme.colors.fgFaint,
        fontSize = 14.sp,
        textAlign = TextAlign.End,
    )
}
