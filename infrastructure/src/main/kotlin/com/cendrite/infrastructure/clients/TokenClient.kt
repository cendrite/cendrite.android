package com.cendrite.infrastructure.clients

import com.cendrite.application.contracts.providers.GetNonceRequest
import com.cendrite.application.contracts.providers.GetNonceResponse
import com.cendrite.application.contracts.providers.ITokenProvider
import com.cendrite.application.contracts.providers.VerifyNonceRequest
import com.cendrite.application.contracts.providers.VerifyNonceResponse
import com.cendrite.domain.common.Result
import com.cendrite.infrastructure.clients.apis.ITokenApi
import com.cendrite.infrastructure.clients.base.ApiClient
import javax.inject.Inject

internal class TokenClient @Inject constructor(
    private val tokenApiClient: ApiClient<ITokenApi>,
) : ITokenProvider {
    override suspend fun getNonce(request: GetNonceRequest): Result<GetNonceResponse> =
        tokenApiClient.handleConduit { getNonce(request.userId, request.deviceId) }

    override suspend fun verifyNonce(request: VerifyNonceRequest): Result<VerifyNonceResponse> =
        tokenApiClient.handleConduit { verifyNonce(request) }
}
