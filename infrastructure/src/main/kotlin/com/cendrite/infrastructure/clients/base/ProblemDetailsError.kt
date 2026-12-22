package com.cendrite.infrastructure.clients.base

import kotlinx.serialization.Serializable

@Serializable
internal class ProblemDetailsError(
    val code: String,
    val type: Int,
    val description: String? = null,
)
