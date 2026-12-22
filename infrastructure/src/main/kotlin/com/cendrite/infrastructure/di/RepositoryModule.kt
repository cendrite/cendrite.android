package com.cendrite.infrastructure.di

import com.cendrite.application.contracts.repositories.IChatStore
import com.cendrite.application.contracts.repositories.IDeviceRepository
import com.cendrite.application.contracts.repositories.IUserRepository
import com.cendrite.infrastructure.persistence.repositories.ChatStore
import com.cendrite.infrastructure.persistence.repositories.DeviceRepository
import com.cendrite.infrastructure.persistence.repositories.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface RepositoryModule {
    @Binds
    fun bindUserRepository(repository: UserRepository): IUserRepository

    @Binds
    fun bindDeviceRepository(repository: DeviceRepository): IDeviceRepository

    @Binds
    fun bindChatStore(store: ChatStore): IChatStore
}
