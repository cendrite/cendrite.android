package com.cendrite.infrastructure.di

import com.cendrite.application.contracts.repositories.IChatStore
import com.cendrite.application.contracts.repositories.IDeviceRepository
import com.cendrite.application.contracts.repositories.IEventRepository
import com.cendrite.application.contracts.repositories.IGroupKeyRepository
import com.cendrite.application.contracts.repositories.IGroupRepository
import com.cendrite.application.contracts.repositories.ILedgerLogRepository
import com.cendrite.application.contracts.repositories.IUserRepository
import com.cendrite.infrastructure.interfaces.IInboxRepository
import com.cendrite.infrastructure.interfaces.IOutboxRepository
import com.cendrite.infrastructure.interfaces.IProtocolStore
import com.cendrite.infrastructure.persistence.repositories.ChatStore
import com.cendrite.infrastructure.persistence.repositories.DeviceRepository
import com.cendrite.infrastructure.persistence.repositories.EventRepository
import com.cendrite.infrastructure.persistence.repositories.GroupKeyRepository
import com.cendrite.infrastructure.persistence.repositories.GroupRepository
import com.cendrite.infrastructure.persistence.repositories.InboxRepository
import com.cendrite.infrastructure.persistence.repositories.LedgerLogRepository
import com.cendrite.infrastructure.persistence.repositories.ProtocolStore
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

    @Binds
    fun bindEventRepository(repository: EventRepository): IEventRepository

    @Binds
    fun bindOutboxRepository(repository: EventRepository): IOutboxRepository

    @Binds
    fun bindInboxRepository(repository: InboxRepository): IInboxRepository

    @Binds
    fun bindProtocolStore(store: ProtocolStore): IProtocolStore

    @Binds
    fun bindGroupRepository(repository: GroupRepository): IGroupRepository

    @Binds
    fun bindGroupKeyRepository(repository: GroupKeyRepository): IGroupKeyRepository

    @Binds
    fun bindLedgerLogRepository(repository: LedgerLogRepository): ILedgerLogRepository
}
