package com.cendrite.presentation.features.signup

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.cendrite.presentation.common.components.loading.LoadingScreen
import com.cendrite.presentation.common.components.onboarding.OnboardingFooter
import com.cendrite.presentation.common.components.onboarding.OnboardingLayout
import com.cendrite.presentation.common.components.onboarding.OnboardingLink
import com.cendrite.presentation.common.theme.CendriteTheme
import com.cendrite.presentation.features.signup.steps.ConfirmStep
import com.cendrite.presentation.features.signup.steps.PhraseStep
import com.cendrite.presentation.features.signup.steps.UsernameStep

private const val TOTAL_STEPS = 3

@Composable
fun SignupScreen(
    state: SignupState,
    onChooseUsername: (String) -> Unit,
    onPhraseSaved: () -> Unit,
    onConfirm: (List<String>) -> Unit,
    onStepBack: () -> Unit,
    onLink: () -> Unit,
    onRecover: () -> Unit,
) {
    when (state.step) {
        SignupStep.Username -> OnboardingLayout(
            title = "Create your account",
            step = 1,
            totalSteps = TOTAL_STEPS,
            footer = {
                OnboardingFooter("Already have an account?") {
                    OnboardingLink(text = "Link this device", onClick = onLink)
                    OnboardingLink(text = "Recover it", onClick = onRecover)
                }
            },
        ) {
            UsernameStep(
                initialUsername = state.username,
                error = state.error,
                busy = state.busy,
                onContinue = onChooseUsername,
            )
        }

        SignupStep.Phrase -> OnboardingLayout(
            title = "Save your recovery phrase",
            step = 2,
            totalSteps = TOTAL_STEPS,
            description = "These 12 words are the only way back into your account if you lose every device " +
                "you're signed in on.",
        ) {
            PhraseStep(words = state.words, onBack = onStepBack, onContinue = onPhraseSaved)
        }

        SignupStep.Confirm -> OnboardingLayout(
            title = "Confirm your phrase",
            step = 3,
            totalSteps = TOTAL_STEPS,
            description = "Enter these words from your recovery phrase to make sure you saved it.",
        ) {
            ConfirmStep(
                confirmIndices = state.confirmIndices,
                error = state.error,
                submitLabel = "Create account",
                onBack = onStepBack,
                onConfirm = onConfirm,
            )
        }

        SignupStep.Working -> LoadingScreen(
            label = "Setting up",
            description = "This only takes a few seconds.",
        )
    }
}

@Composable
private fun SignupPreview(state: SignupState) {
    CendriteTheme {
        SignupScreen(state, {}, {}, {}, {}, {}, {})
    }
}

@PreviewLightDark
@Composable
private fun UsernamePreview() = SignupPreview(SignupState())

@PreviewLightDark
@Composable
private fun PhrasePreview() =
    SignupPreview(SignupState(SignupStep.Phrase, words = List(11) { "abandon" } + "about"))

@PreviewLightDark
@Composable
private fun ConfirmPreview() = SignupPreview(SignupState(SignupStep.Confirm, confirmIndices = listOf(1, 6, 10)))
