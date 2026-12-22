package com.cendrite.presentation.features.link

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.components.onboarding.FieldError
import com.cendrite.presentation.common.components.onboarding.FieldLabel
import com.cendrite.presentation.common.components.onboarding.OnboardingActions
import com.cendrite.presentation.common.components.onboarding.OnboardingButton
import com.cendrite.presentation.common.components.onboarding.OnboardingField
import com.cendrite.presentation.common.components.onboarding.OnboardingFooter
import com.cendrite.presentation.common.components.onboarding.OnboardingLayout
import com.cendrite.presentation.common.components.onboarding.OnboardingLink
import com.cendrite.presentation.common.theme.CendriteTheme

private const val CODE_MAX = 20

@Composable
fun LinkScreen(
    state: LinkState,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit,
    onRecover: () -> Unit,
    onBack: () -> Unit,
) {
    if (state.fingerprint != null) {
        ApproveLink(state.fingerprint, state.error, onCancel)
    } else {
        EnterCode(state, onSubmit, onRecover, onBack)
    }
}

@Composable
private fun EnterCode(state: LinkState, onSubmit: (String) -> Unit, onRecover: () -> Unit, onBack: () -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }
    val message = validationError ?: state.error

    fun submit() {
        validationError = if (code.isBlank()) "Enter the code shown on your other device." else null
        if (validationError == null) onSubmit(code.trim())
    }

    OnboardingLayout(
        title = "Link this device",
        description = "On a device you're signed in on, open Settings\u00A0→\u00A0Devices and get a code.",
        footer = {
            OnboardingFooter("No other device?") {
                OnboardingLink(text = "Use your recovery phrase", onClick = onRecover)
            }
        },
    ) {
        Column {
            FieldLabel("Code")
            OnboardingField(
                value = code,
                onValueChange = {
                    code = it.uppercase().take(CODE_MAX)
                    validationError = null
                },
                label = "Code",
                placeholder = "XXXXX-XXXXX",
                invalid = message != null,
                monospace = true,
                letterSpacing = 2.25.sp,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (!state.busy) submit() }),
            )
            FieldError(message)
            OnboardingActions {
                OnboardingButton(text = "Continue", onClick = ::submit, enabled = !state.busy)
                OnboardingLink(text = "Back", onClick = onBack)
            }
        }
    }
}

@Composable
private fun ApproveLink(fingerprint: String, error: String?, onCancel: () -> Unit) {
    OnboardingLayout(
        title = "Approve on your other device",
        description = "On your signed-in device, pick the code that matches this one.",
    ) {
        Column {
            Text(
                text = fingerprint,
                modifier = Modifier.fillMaxWidth(),
                fontFamily = FontFamily.Monospace,
                fontSize = 30.sp,
                lineHeight = 38.sp,
                letterSpacing = 4.5.sp,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Waiting for approval…",
                modifier = Modifier
                    .padding(top = 24.dp)
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
                color = CendriteTheme.colors.fgSubtle,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            FieldError(error)
            OnboardingActions {
                OnboardingLink(text = "Cancel", onClick = onCancel)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun EnterCodePreview() {
    CendriteTheme { LinkScreen(LinkState(), {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun ApproveLinkPreview() {
    CendriteTheme { LinkScreen(LinkState(fingerprint = "482 913"), {}, {}, {}, {}) }
}
