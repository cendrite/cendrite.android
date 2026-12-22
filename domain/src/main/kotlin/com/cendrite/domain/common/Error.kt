package com.cendrite.domain.common

data class Error(
    val code: String,
    val type: ErrorType,
    val description: String? = null,
) {
    companion object {
        inline fun <reified T> notFound(id: String): Error =
            Error("entity.not.found", ErrorType.NotFound, "Could not find ${T::class.simpleName} with ID $id.")

        fun unauthorized(): Error = Error("unauthorized", ErrorType.Unauthorized)

        fun validation(description: String): Error = Error("validation.error", ErrorType.Validation, description)

        fun failure(description: String? = null): Error = Error("internal.error", ErrorType.Failure, description)

        fun badRequest(code: String, description: String): Error = Error(code, ErrorType.BadRequest, description)

        fun conflict(description: String? = null): Error = Error("conflict", ErrorType.Conflict, description)
    }
}
