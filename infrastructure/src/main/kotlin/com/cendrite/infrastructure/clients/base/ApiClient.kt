package com.cendrite.infrastructure.clients.base

import com.cendrite.domain.common.Error
import com.cendrite.domain.common.Result
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED
import java.time.Instant

internal class ApiClient<TApi : Any>(
    baseUrl: String,
    api: Class<TApi>,
    httpClient: OkHttpClient,
) {
    private val api: TApi = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(httpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(api)

    suspend fun <T> handleConduit(request: suspend TApi.() -> T): Result<T> =
        try {
            Result.ok(api.request())
        } catch (exception: HttpException) {
            Result.fail(toError(exception))
        } catch (_: IOException) {
            Result.fail(Error.failure("Could not reach the server."))
        } catch (_: SerializationException) {
            Result.fail(Error.failure("The server sent an unexpected response."))
        }

    private fun toError(exception: HttpException): Error {
        val unknown = if (exception.code() == HTTP_UNAUTHORIZED) Error.unauthorized() else Error.failure()

        return try {
            json.decodeFromString<ProblemDetails>(exception.response()?.errorBody()?.string().orEmpty()).toError()
        } catch (_: SerializationException) {
            unknown
        } catch (_: IOException) {
            unknown
        }
    }

    private companion object {
        val json = Json {
            ignoreUnknownKeys = true
            serializersModule = SerializersModule { contextual(Instant::class, InstantSerializer) }
        }
    }
}
