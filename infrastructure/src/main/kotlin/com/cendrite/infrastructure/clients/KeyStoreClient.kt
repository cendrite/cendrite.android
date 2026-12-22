package com.cendrite.infrastructure.clients

import com.cendrite.application.contracts.providers.CreatePreKeyBundleRequest
import com.cendrite.application.contracts.providers.IKeyStoreProvider
import com.cendrite.domain.common.Result
import com.cendrite.infrastructure.clients.apis.IKeyStoreApi
import com.cendrite.infrastructure.clients.base.ApiClient
import javax.inject.Inject

internal class KeyStoreClient @Inject constructor(
    private val keyStoreApiClient: ApiClient<IKeyStoreApi>,
) : IKeyStoreProvider {
    override suspend fun createKeyBundle(request: CreatePreKeyBundleRequest): Result<Unit> =
        keyStoreApiClient.handleConduit { createKeyBundle(request) }
}
