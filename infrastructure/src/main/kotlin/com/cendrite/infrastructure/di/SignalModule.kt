package com.cendrite.infrastructure.di

import com.cendrite.application.contracts.services.ISignalManager
import com.cendrite.infrastructure.clients.base.Urls
import com.cendrite.infrastructure.services.TokenManager
import com.cendrite.infrastructure.signal.HubConnectionFactory
import com.cendrite.infrastructure.signal.IHubHandler
import com.cendrite.infrastructure.signal.SignalManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface SignalModule {
    @Multibinds
    fun hubHandlers(): Set<IHubHandler>

    companion object {
        @Provides
        @Singleton
        fun provideSignalManager(
            tokenManager: TokenManager,
            handlers: Set<@JvmSuppressWildcards IHubHandler>,
        ): ISignalManager = SignalManager(HubConnectionFactory(Urls.RELAY, tokenManager), handlers)
    }
}
