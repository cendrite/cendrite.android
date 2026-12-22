package com.cendrite.infrastructure.clients.apis

import com.cendrite.application.contracts.providers.GetNonceResponse
import com.cendrite.application.contracts.providers.VerifyNonceRequest
import com.cendrite.application.contracts.providers.VerifyNonceResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

internal interface ITokenApi {
    @GET("nonce")
    suspend fun getNonce(@Query("userId") userId: String, @Query("deviceId") deviceId: String): GetNonceResponse

    @POST("verify-nonce")
    suspend fun verifyNonce(@Body request: VerifyNonceRequest): VerifyNonceResponse
}
