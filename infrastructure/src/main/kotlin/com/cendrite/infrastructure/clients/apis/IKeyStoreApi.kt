package com.cendrite.infrastructure.clients.apis

import com.cendrite.application.contracts.providers.CreatePreKeyBundleRequest
import retrofit2.http.Body
import retrofit2.http.POST

internal interface IKeyStoreApi {
    @POST(".")
    suspend fun createKeyBundle(@Body request: CreatePreKeyBundleRequest)
}
