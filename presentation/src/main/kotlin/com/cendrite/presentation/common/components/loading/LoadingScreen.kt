package com.cendrite.presentation.common.components.loading

import android.animation.ValueAnimator
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.theme.CendriteTheme
import kotlinx.coroutines.delay

private const val LOGO_MS = 600L
private const val TYPE_MS = 30L
private const val HOLD_MS = 600L
private const val SHUFFLE_MS = 70L
private const val TRANSITION_MS = 700L
private const val FRAME_MS = 35L
private const val FADE_MS = 500

@Composable
fun LoadingScreen(
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    onSettled: () -> Unit = {},
) {
    val colors = CendriteTheme.colors
    val reducedMotion = remember { !ValueAnimator.areAnimatorsEnabled() }
    val currentOnSettled by rememberUpdatedState(onSettled)
    var logoVisible by remember { mutableStateOf(reducedMotion) }
    var display by remember(label) { mutableStateOf(if (reducedMotion) label else "") }
    var settled by remember(label) { mutableStateOf(reducedMotion) }

    LaunchedEffect(label) {
        if (!reducedMotion) {
            logoVisible = true
            delay(LOGO_MS)

            var cipher = cipherOf(label)
            for (length in 1..cipher.length) {
                display = cipher.take(length)
                delay(TYPE_MS)
            }

            for (elapsed in 0 until HOLD_MS step SHUFFLE_MS) {
                cipher = cipherOf(label)
                display = cipher
                delay(SHUFFLE_MS)
            }

            for (elapsed in 0..TRANSITION_MS step FRAME_MS) {
                display = scrambleFrame(cipher, label, elapsed.toFloat() / TRANSITION_MS)
                delay(FRAME_MS)
            }
            settled = true
        }
        currentOnSettled()
    }

    val logoAlpha by animateFloatAsState(if (logoVisible) 1f else 0f, tween(FADE_MS), label = "logoAlpha")
    val logoOffset by animateDpAsState(if (logoVisible) 0.dp else 8.dp, tween(FADE_MS), label = "logoOffset")
    val labelColor by animateColorAsState(if (settled) colors.fg else colors.fgSubtle, tween(FADE_MS), label = "label")
    val descriptionAlpha by animateFloatAsState(if (settled) 1f else 0f, tween(FADE_MS), label = "description")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        FinchMark(
            Modifier
                .offset(y = logoOffset)
                .alpha(logoAlpha)
                .height(80.dp),
        )
        Text(
            text = display,
            modifier = Modifier
                .padding(top = 32.dp)
                .clearAndSetSemantics { contentDescription = label },
            color = labelColor,
            fontFamily = FontFamily.Monospace,
            fontSize = 18.sp,
            lineHeight = 27.sp,
            letterSpacing = 0.45.sp,
            maxLines = 1,
        )
        if (description != null) {
            Text(
                text = description,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .alpha(descriptionAlpha),
                color = colors.fgSubtle,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LoadingScreenPreview() {
    CendriteTheme {
        LoadingScreen(label = "Setting up", description = "This only takes a few seconds.")
    }
}
