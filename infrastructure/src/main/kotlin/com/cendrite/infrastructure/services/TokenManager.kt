package com.cendrite.infrastructure.services

import com.cendrite.application.contracts.providers.GetNonceRequest
import com.cendrite.application.contracts.providers.ITokenProvider
import com.cendrite.application.contracts.providers.VerifyNonceRequest
import com.cendrite.application.contracts.providers.VerifyNonceResponse
import com.cendrite.application.contracts.services.INonceSigner
import com.cendrite.application.contracts.services.ITokenManager
import com.cendrite.domain.common.Error
import com.cendrite.domain.common.Result
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class TokenManager @Inject constructor(
    private val tokenProvider: ITokenProvider,
    private val nonceSigner: INonceSigner,
) : ITokenManager {
    private val refreshLock = Mutex()

    @Volatile
    private var device: GetNonceRequest? = null

    @Volatile
    private var tokens: VerifyNonceResponse? = null

    override suspend fun init(userId: String, deviceId: String): Result<Unit> = refreshLock.withLock {
        tokens = null
        device = GetNonceRequest(userId, deviceId)
        generateTokensViaNonce(announce = true)
    }

    override suspend fun refreshTokens(): Result<Unit> {
        val current = tokens

        return refreshLock.withLock {
            if (tokens !== current) Result.ok() else generateTokensViaNonce(announce = false)
        }
    }

    override fun disableAndClear() {
        device = null
        tokens = null
    }

    fun getJwt(): String? = tokens?.jwt

    suspend fun getValidJwt(): Result<String> {
        val expiresAt = tokens?.expiresAt
        if (expiresAt == null || expiresAt.minus(EXPIRY_MARGIN).isBefore(Instant.now())) {
            val refreshed = refreshTokens()
            if (refreshed is Result.Failure) return refreshed
        }

        return getJwt()?.let { Result.ok(it) } ?: Result.fail(Error.unauthorized())
    }

    private suspend fun generateTokensViaNonce(announce: Boolean): Result<Unit> {
        val current = device ?: return Result.fail(Error.unauthorized())

        val nonce = when (val result = tokenProvider.getNonce(current)) {
            is Result.Success -> result.value
            is Result.Failure -> return result
        }

        val verified = tokenProvider.verifyNonce(
            VerifyNonceRequest(
                userId = current.userId,
                deviceId = current.deviceId,
                nonceId = nonce.nonceId,
                nonce = nonceSigner.signNonce(nonce.nonceValue),
                announce = announce,
                tokenRequests = emptyList(),
            ),
        )

        return when (verified) {
            is Result.Failure -> verified
            is Result.Success -> {
                if (device !== current) return Result.fail(Error.unauthorized())
                tokens = verified.value
                Result.ok()
            }
        }
    }

    private companion object {
        val EXPIRY_MARGIN: Duration = Duration.ofMinutes(1)
    }
}
