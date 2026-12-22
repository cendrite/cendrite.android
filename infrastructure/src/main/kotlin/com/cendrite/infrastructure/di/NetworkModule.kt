package com.cendrite.infrastructure.di

import com.cendrite.application.contracts.providers.IKeyStoreProvider
import com.cendrite.application.contracts.providers.ITokenProvider
import com.cendrite.infrastructure.clients.KeyStoreClient
import com.cendrite.infrastructure.clients.TokenClient
import com.cendrite.infrastructure.clients.apis.IKeyStoreApi
import com.cendrite.infrastructure.clients.apis.ITokenApi
import com.cendrite.infrastructure.clients.base.ApiClient
import com.cendrite.infrastructure.clients.base.TokenAuthenticator
import com.cendrite.infrastructure.clients.base.TokenInterceptor
import com.cendrite.infrastructure.clients.base.Urls
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface NetworkModule {
    @Binds
    fun bindTokenProvider(client: TokenClient): ITokenProvider

    @Binds
    fun bindKeyStoreProvider(client: KeyStoreClient): IKeyStoreProvider

    companion object {
        @Provides
        @Singleton
        fun provideTokenApiClient(): ApiClient<ITokenApi> =
            ApiClient(Urls.AUTH, ITokenApi::class.java, OkHttpClient())

        @Provides
        @Singleton
        fun provideAuthenticatedHttpClient(
            tokenInterceptor: TokenInterceptor,
            tokenAuthenticator: TokenAuthenticator,
        ): OkHttpClient = OkHttpClient.Builder()
            .addInterceptor(tokenInterceptor)
            .authenticator(tokenAuthenticator)
            .build()

        @Provides
        @Singleton
        fun provideKeyStoreApiClient(httpClient: OkHttpClient): ApiClient<IKeyStoreApi> =
            ApiClient(Urls.KEYSTORE, IKeyStoreApi::class.java, httpClient)
    }
}
