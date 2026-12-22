package com.cendrite.presentation.features.signup.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cendrite.presentation.common.components.onboarding.FieldError
import com.cendrite.presentation.common.components.onboarding.FieldLabel
import com.cendrite.presentation.common.components.onboarding.OnboardingActions
import com.cendrite.presentation.common.components.onboarding.OnboardingButton
import com.cendrite.presentation.common.components.onboarding.OnboardingField
import com.cendrite.presentation.common.components.onboarding.OnboardingLink
import com.cendrite.presentation.common.components.onboarding.recoveryWordKeyboard

@Composable
internal fun ConfirmStep(
    confirmIndices: List<Int>,
    error: String?,
    submitLabel: String,
    onBack: () -> Unit,
    onConfirm: (List<String>) -> Unit,
) {
    var answers by remember(confirmIndices) { mutableStateOf(confirmIndices.map { "" }) }
    val complete = answers.all { it.isNotBlank() }

    fun submit() {
        if (complete) onConfirm(answers.map { it.trim().lowercase() })
    }

    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            confirmIndices.forEachIndexed { position, index ->
                Column(Modifier.weight(1f)) {
                    FieldLabel("Word ${index + 1}")
                    OnboardingField(
                        value = answers[position],
                        onValueChange = { value ->
                            answers = answers.mapIndexed { i, answer -> if (i == position) value else answer }
                        },
                        label = "Word ${index + 1}",
                        monospace = true,
                        keyboardOptions = recoveryWordKeyboard(isLast = position == confirmIndices.lastIndex),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                    )
                }
            }
        }
        FieldError(error)
        OnboardingActions {
            OnboardingButton(text = submitLabel, onClick = ::submit, enabled = complete)
            OnboardingLink(text = "Show words again", onClick = onBack)
        }
    }
}
