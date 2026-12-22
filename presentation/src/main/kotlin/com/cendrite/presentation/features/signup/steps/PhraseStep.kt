package com.cendrite.presentation.features.signup.steps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.components.onboarding.OnboardingActions
import com.cendrite.presentation.common.components.onboarding.OnboardingButton
import com.cendrite.presentation.common.components.onboarding.OnboardingLink
import com.cendrite.presentation.common.components.onboarding.WordNumber
import com.cendrite.presentation.common.theme.CendriteTheme

private const val COLUMNS = 2

@Composable
internal fun PhraseStep(words: List<String>, onBack: () -> Unit, onContinue: () -> Unit) {
    val colors = CendriteTheme.colors
    var savedIt by rememberSaveable { mutableStateOf(false) }

    Column {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            words.chunked(COLUMNS).forEachIndexed { row, rowWords ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowWords.forEachIndexed { column, word ->
                        Word(number = row * COLUMNS + column + 1, word = word, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Row(
            Modifier
                .padding(top = 24.dp)
                .height(IntrinsicSize.Min),
        ) {
            Box(
                Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(colors.warning),
            )
            Text(
                text = "Keep these words somewhere safe. We strongly advise against saving them in a file or a " +
                    "screenshot. Anyone who has them can take over your account, and if you lose them without " +
                    "another device to link, it's gone for good.",
                modifier = Modifier.padding(start = 14.dp),
                color = colors.fgSubtle,
                fontSize = 14.sp,
                lineHeight = 22.sp,
            )
        }
        Row(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth()
                .toggleable(value = savedIt, role = Role.Checkbox, onValueChange = { savedIt = it })
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = savedIt,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = colors.fg,
                    uncheckedColor = colors.fgFaint,
                    checkmarkColor = colors.canvas,
                ),
            )
            Text(text = "I've written down all 12 words", color = colors.fgMuted, fontSize = 14.sp)
        }
        OnboardingActions {
            OnboardingButton(text = "Continue", onClick = onContinue, enabled = savedIt)
            OnboardingLink(text = "Back", onClick = onBack)
        }
    }
}

@Composable
private fun Word(number: Int, word: String, modifier: Modifier = Modifier) {
    val colors = CendriteTheme.colors

    Row(
        modifier = modifier
            .height(44.dp)
            .background(colors.canvas, RoundedCornerShape(6.dp))
            .border(1.dp, colors.lineStrong, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WordNumber(number)
        Text(text = word, fontFamily = FontFamily.Monospace, fontSize = 15.sp, maxLines = 1)
    }
}
