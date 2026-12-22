package com.cendrite.infrastructure.clients.base

import com.cendrite.domain.common.Result
import com.cendrite.infrastructure.services.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

internal class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.priorResponse != null) return null

        val rejected = response.request.header("Authorization")
        if (rejected == tokenManager.getJwt()?.let { "Bearer $it" }) {
            if (runBlocking { tokenManager.refreshTokens() } is Result.Failure) return null
        }

        val jwt = tokenManager.getJwt() ?: return null
        return response.request.newBuilder().header("Authorization", "Bearer $jwt").build()
    }
}
