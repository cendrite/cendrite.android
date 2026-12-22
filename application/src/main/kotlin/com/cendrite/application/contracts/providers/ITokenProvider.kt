package com.cendrite.application.contracts.providers

import com.cendrite.domain.common.Result

interface ITokenProvider {
    suspend fun getNonce(request: GetNonceRequest): Result<GetNonceResponse>

    suspend fun verifyNonce(request: VerifyNonceRequest): Result<VerifyNonceResponse>
}
