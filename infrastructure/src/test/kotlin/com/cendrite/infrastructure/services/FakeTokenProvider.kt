package com.cendrite.infrastructure.services

import com.cendrite.application.contracts.providers.GetNonceRequest
import com.cendrite.application.contracts.providers.GetNonceResponse
import com.cendrite.application.contracts.providers.ITokenProvider
import com.cendrite.application.contracts.providers.VerifyNonceRequest
import com.cendrite.application.contracts.providers.VerifyNonceResponse
import com.cendrite.domain.common.Error
import com.cendrite.domain.common.Result
import kotlinx.coroutines.delay
import java.time.Instant

internal class FakeTokenProvider : ITokenProvider {
    val verifyRequests = mutableListOf<VerifyNonceRequest>()
    var expiresAt: Instant = Instant.now().plusSeconds(900)
    var nonceError: Error? = null
    var beforeVerify: () -> Unit = {}

    override suspend fun getNonce(request: GetNonceRequest): Result<GetNonceResponse> {
        delay(1)
        return nonceError?.let { Result.fail(it) } ?: Result.ok(GetNonceResponse("nonce", request.deviceId, "value"))
    }

    override suspend fun verifyNonce(request: VerifyNonceRequest): Result<VerifyNonceResponse> {
        beforeVerify()
        verifyRequests.add(request)
        return Result.ok(VerifyNonceResponse("jwt-${verifyRequests.size}", expiresAt))
    }
}
