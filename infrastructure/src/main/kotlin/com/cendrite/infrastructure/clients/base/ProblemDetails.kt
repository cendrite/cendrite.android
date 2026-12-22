package com.cendrite.infrastructure.clients.base

import com.cendrite.domain.common.Error
import com.cendrite.domain.common.ErrorType
import kotlinx.serialization.Serializable

@Serializable
internal class ProblemDetails(
    val title: String? = null,
    val detail: String? = null,
    val errors: List<ProblemDetailsError> = emptyList(),
) {
    fun toError(): Error {
        val error = errors.firstOrNull() ?: return Error.failure(detail ?: title)

        return Error(
            code = error.code,
            type = ErrorType.entries.firstOrNull { it.value == error.type } ?: ErrorType.Failure,
            description = error.description ?: detail ?: title,
        )
    }
}
