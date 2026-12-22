package com.cendrite.application.contracts.providers

import com.cendrite.domain.common.Result

interface IKeyStoreProvider {
    suspend fun createKeyBundle(request: CreatePreKeyBundleRequest): Result<Unit>
}
