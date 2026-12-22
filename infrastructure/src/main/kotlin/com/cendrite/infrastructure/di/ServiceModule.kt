package com.cendrite.infrastructure.di

import com.cendrite.application.contracts.services.IAccountKey
import com.cendrite.application.contracts.services.IKeyGenerator
import com.cendrite.application.contracts.services.INonceSigner
import com.cendrite.infrastructure.crypto.AccountKey
import com.cendrite.infrastructure.services.KeyGenerator
import com.cendrite.infrastructure.services.NonceSigner
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface ServiceModule {
    @Binds
    fun bindAccountKey(accountKey: AccountKey): IAccountKey

    @Binds
    fun bindNonceSigner(nonceSigner: NonceSigner): INonceSigner

    @Binds
    fun bindKeyGenerator(keyGenerator: KeyGenerator): IKeyGenerator
}
