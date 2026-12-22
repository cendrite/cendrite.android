package com.cendrite.presentation.common.components.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.components.loading.FinchMark
import com.cendrite.presentation.common.theme.CendriteTheme

@Composable
internal fun OnboardingLayout(
    title: String,
    modifier: Modifier = Modifier,
    step: Int? = null,
    totalSteps: Int = 0,
    description: String? = null,
    footer: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val colors = CendriteTheme.colors

    Column(
        modifier
            .fillMaxSize()
            .background(colors.canvas)
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            FinchMark(Modifier.height(36.dp))
            Column(
                Modifier
                    .padding(top = 28.dp)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .background(colors.surface, RoundedCornerShape(16.dp))
                    .border(1.dp, colors.line, RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (step != null) StepIndicator(step, totalSteps)
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.6).sp,
                    textAlign = TextAlign.Center,
                )
                if (description != null) {
                    Text(
                        text = description,
                        modifier = Modifier.padding(top = 12.dp),
                        color = colors.fgSubtle,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Center,
                    )
                }
                Box(
                    Modifier
                        .padding(top = 32.dp)
                        .fillMaxWidth(),
                ) {
                    content()
                }
            }
            Box(Modifier.padding(top = 24.dp)) { footer() }
        }
        bottomBar()
    }
}

@Composable
private fun StepIndicator(step: Int, totalSteps: Int) {
    Row(
        modifier = Modifier
            .padding(bottom = 28.dp)
            .width(160.dp)
            .clearAndSetSemantics { contentDescription = "Step $step of $totalSteps" },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(totalSteps) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .background(
                        if (index < step) CendriteTheme.colors.fg else CendriteTheme.colors.lineStrong,
                        CircleShape,
                    ),
            )
        }
    }
}
