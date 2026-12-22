package com.cendrite.presentation.features.recover

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.components.loading.LoadingScreen
import com.cendrite.presentation.common.components.onboarding.FieldError
import com.cendrite.presentation.common.components.onboarding.OnboardingActions
import com.cendrite.presentation.common.components.onboarding.OnboardingButton
import com.cendrite.presentation.common.components.onboarding.OnboardingField
import com.cendrite.presentation.common.components.onboarding.OnboardingFooter
import com.cendrite.presentation.common.components.onboarding.OnboardingLayout
import com.cendrite.presentation.common.components.onboarding.OnboardingLink
import com.cendrite.presentation.common.components.onboarding.recoveryWordKeyboard
import com.cendrite.presentation.common.components.onboarding.suggestWords
import com.cendrite.presentation.common.theme.CendriteTheme

private const val COLUMNS = 2

@Composable
fun RecoverScreen(
    state: RecoverState,
    onWordsChange: (Int, String) -> Unit,
    onRecover: () -> Unit,
    onLink: () -> Unit,
    onBack: () -> Unit,
) {
    if (state.working) {
        LoadingScreen(label = "Recovering", description = "This only takes a few seconds.")
        return
    }

    val focusManager = LocalFocusManager.current
    var focusedIndex by remember { mutableStateOf<Int?>(null) }
    val suggestions = focusedIndex?.let { suggestWords(state.words[it], state.wordlist) }.orEmpty()

    OnboardingLayout(
        title = "Recover your account",
        description = "Enter the 12 words of your recovery phrase. This phone is added as a new device and your " +
            "other devices are told about it. Message history isn't restored.",
        footer = {
            OnboardingFooter("Signed in on another device?") {
                OnboardingLink(text = "Link this one instead", onClick = onLink)
            }
        },
        bottomBar = {
            WordSuggestions(suggestions) { word ->
                focusedIndex?.let { index ->
                    onWordsChange(index, word)
                    if (index < state.words.lastIndex) focusManager.moveFocus(FocusDirection.Next)
                }
            }
        },
    ) {
        Column {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.words.indices.chunked(COLUMNS).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { index ->
                            OnboardingField(
                                value = state.words[index],
                                onValueChange = { onWordsChange(index, it) },
                                label = "Word ${index + 1}",
                                modifier = Modifier
                                    .weight(1f)
                                    .onFocusChanged { focus ->
                                        if (focus.isFocused) focusedIndex = index
                                        else if (focusedIndex == index) focusedIndex = null
                                    },
                                number = index + 1,
                                invalid = index in state.invalid,
                                monospace = true,
                                keyboardOptions = recoveryWordKeyboard(isLast = index == state.words.lastIndex),
                                keyboardActions = KeyboardActions(onDone = { onRecover() }),
                            )
                        }
                    }
                }
            }
            Text(
                text = "You can paste the whole phrase into the first box.",
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth(),
                color = CendriteTheme.colors.fgFaint,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            FieldError(state.error)
            OnboardingActions {
                OnboardingButton(text = "Recover account", onClick = onRecover)
                OnboardingLink(text = "Back", onClick = onBack)
            }
        }
    }
}

@Composable
private fun WordSuggestions(suggestions: List<String>, onPick: (String) -> Unit) {
    if (suggestions.isEmpty()) return

    Row(
        Modifier
            .fillMaxWidth()
            .background(CendriteTheme.colors.overlay)
            .horizontalScroll(rememberScrollState()),
    ) {
        suggestions.forEach { word ->
            TextButton(onClick = { onPick(word) }) {
                Text(
                    text = word,
                    color = CendriteTheme.colors.fg,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 15.sp,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun RecoverScreenPreview() {
    CendriteTheme {
        RecoverScreen(RecoverState(), { _, _ -> }, {}, {}, {})
    }
}
