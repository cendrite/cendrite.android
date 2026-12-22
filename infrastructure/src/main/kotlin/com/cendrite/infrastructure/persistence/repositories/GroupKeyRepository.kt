package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.application.contracts.repositories.IGroupKeyRepository
import com.cendrite.domain.encryption.GroupEpochKey
import com.cendrite.domain.encryption.GroupWriteKey
import com.cendrite.domain.encryption.PendingGroupWriteKey
import com.cendrite.infrastructure.persistence.CendriteDatabase
import com.cendrite.infrastructure.persistence.mappers.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class GroupKeyRepository @Inject constructor(
    private val database: CendriteDatabase,
) : IGroupKeyRepository {
    override suspend fun saveWriteKey(writeKey: GroupWriteKey) {
        withContext(Dispatchers.IO) {
            database.groupWriteKeyQueries.save(
                group_id = writeKey.groupId,
                public_key = writeKey.publicKey,
                private_key = writeKey.privateKey,
                is_invite = writeKey.isInvite,
            )
        }
    }

    override suspend fun getWriteKey(groupId: String): GroupWriteKey? = withContext(Dispatchers.IO) {
        database.groupWriteKeyQueries.get(groupId).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun savePendingWriteKey(writeKey: PendingGroupWriteKey) {
        withContext(Dispatchers.IO) {
            database.pendingGroupWriteKeyQueries.save(
                group_id = writeKey.groupId,
                public_key = writeKey.publicKey,
                private_key = writeKey.privateKey,
            )
        }
    }

    override suspend fun getPendingWriteKey(groupId: String): PendingGroupWriteKey? = withContext(Dispatchers.IO) {
        database.pendingGroupWriteKeyQueries.get(groupId).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun deletePendingWriteKey(groupId: String) {
        withContext(Dispatchers.IO) { database.pendingGroupWriteKeyQueries.deleteByGroupId(groupId) }
    }

    override suspend fun saveEpochKey(epochKey: GroupEpochKey) {
        withContext(Dispatchers.IO) {
            database.groupEpochKeyQueries.save(epochKey.groupId, epochKey.epoch, epochKey.key)
        }
    }

    override suspend fun getEpochKey(groupId: String, epoch: Long): GroupEpochKey? = withContext(Dispatchers.IO) {
        database.groupEpochKeyQueries.get(groupId, epoch).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun getEpochKeys(groupId: String): List<GroupEpochKey> = withContext(Dispatchers.IO) {
        database.groupEpochKeyQueries.getByGroupId(groupId).executeAsList().map { it.toDomain() }
    }

    override suspend fun deleteForGroup(groupId: String) = withContext(Dispatchers.IO) {
        database.transaction {
            database.groupWriteKeyQueries.deleteByGroupId(groupId)
            database.pendingGroupWriteKeyQueries.deleteByGroupId(groupId)
            database.groupEpochKeyQueries.deleteByGroupId(groupId)
        }
    }

    override suspend fun deleteAll() = withContext(Dispatchers.IO) {
        database.transaction {
            database.groupWriteKeyQueries.deleteAll()
            database.pendingGroupWriteKeyQueries.deleteAll()
            database.groupEpochKeyQueries.deleteAll()
        }
    }
}
