package com.cendrite.presentation.features.signup

data class SignupState(
    val step: SignupStep = SignupStep.Username,
    val username: String = "",
    val words: List<String> = emptyList(),
    val confirmIndices: List<Int> = emptyList(),
    val error: String? = null,
    val busy: Boolean = false,
)
