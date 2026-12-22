package com.cendrite.presentation.common.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.R

@OptIn(ExperimentalTextApi::class)
private fun inter(weight: FontWeight): Font =
    Font(R.font.inter, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))

internal val Inter = FontFamily(inter(FontWeight.Normal), inter(FontWeight.Medium), inter(FontWeight.SemiBold))

private val base = Typography()

internal val Typography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = Inter),
    displayMedium = base.displayMedium.copy(fontFamily = Inter),
    displaySmall = base.displaySmall.copy(fontFamily = Inter),
    headlineLarge = base.headlineLarge.copy(fontFamily = Inter),
    headlineMedium = base.headlineMedium.copy(fontFamily = Inter),
    headlineSmall = base.headlineSmall.copy(fontFamily = Inter),
    titleLarge = base.titleLarge.copy(fontFamily = Inter, letterSpacing = 0.sp),
    titleMedium = base.titleMedium.copy(fontFamily = Inter, letterSpacing = 0.sp),
    titleSmall = base.titleSmall.copy(fontFamily = Inter, letterSpacing = 0.sp),
    bodyLarge = base.bodyLarge.copy(fontFamily = Inter, letterSpacing = 0.sp),
    bodyMedium = base.bodyMedium.copy(fontFamily = Inter, letterSpacing = 0.sp),
    bodySmall = base.bodySmall.copy(fontFamily = Inter, letterSpacing = 0.sp),
    labelLarge = base.labelLarge.copy(fontFamily = Inter, letterSpacing = 0.sp),
    labelMedium = base.labelMedium.copy(fontFamily = Inter, letterSpacing = 0.sp),
    labelSmall = base.labelSmall.copy(fontFamily = Inter, letterSpacing = 0.sp),
)
