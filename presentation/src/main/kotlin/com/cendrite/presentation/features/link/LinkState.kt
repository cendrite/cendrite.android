package com.cendrite.presentation.features.link

data class LinkState(
    val fingerprint: String? = null,
    val error: String? = null,
    val busy: Boolean = false,
)
