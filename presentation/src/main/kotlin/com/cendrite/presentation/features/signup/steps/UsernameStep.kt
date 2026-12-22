package com.cendrite.presentation.features.signup.steps

import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cendrite.presentation.common.components.onboarding.FieldError
import com.cendrite.presentation.common.components.onboarding.FieldLabel
import com.cendrite.presentation.common.components.onboarding.OnboardingActions
import com.cendrite.presentation.common.components.onboarding.OnboardingButton
import com.cendrite.presentation.common.components.onboarding.OnboardingField
import com.cendrite.presentation.common.components.onboarding.USERNAME_MAX
import com.cendrite.presentation.common.components.onboarding.validateUsername
import com.cendrite.presentation.common.theme.CendriteTheme

private const val INPUT_MAX = USERNAME_MAX + 10

@Composable
internal fun UsernameStep(
    initialUsername: String,
    error: String?,
    busy: Boolean,
    onContinue: (String) -> Unit,
) {
    var username by rememberSaveable { mutableStateOf(initialUsername) }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }
    val message = validationError ?: error

    fun submit() {
        validationError = validateUsername(username)
        if (validationError == null) onContinue(username.trim())
    }

    Column {
        FieldLabel("Username")
        OnboardingField(
            value = username,
            onValueChange = {
                username = it.take(INPUT_MAX)
                validationError = null
            },
            label = "Username",
            placeholder = "alice",
            invalid = message != null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { if (!busy) submit() }),
        )
        Text(
            text = buildAnnotatedString {
                append("Shown to your friends, with a tag like ")
                withStyle(SpanStyle(fontFamily = FontFamily.Monospace)) { append("alice#4F21KD") }
                append(" so names never clash.")
            },
            modifier = Modifier.padding(top = 8.dp),
            color = CendriteTheme.colors.fgFaint,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        FieldError(message)
        OnboardingActions {
            OnboardingButton(text = "Continue", onClick = ::submit, enabled = !busy)
        }
    }
}
