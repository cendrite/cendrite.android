package com.cendrite.infrastructure.clients.base

import com.cendrite.infrastructure.services.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

internal class TokenInterceptor @Inject constructor(
    private val tokenManager: TokenManager,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val jwt = tokenManager.getJwt() ?: return chain.proceed(chain.request())

        return chain.proceed(chain.request().newBuilder().header("Authorization", "Bearer $jwt").build())
    }
}
