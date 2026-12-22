package com.cendrite.domain.common

sealed interface Result<out T> {
    data class Success<out T>(val value: T) : Result<T>

    data class Failure(val error: Error) : Result<Nothing>

    companion object {
        fun ok(): Result<Unit> = Success(Unit)

        fun <T> ok(value: T): Result<T> = Success(value)

        fun fail(error: Error): Result<Nothing> = Failure(error)
    }
}
