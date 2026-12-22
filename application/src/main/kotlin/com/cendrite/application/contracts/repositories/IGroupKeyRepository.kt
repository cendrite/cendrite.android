package com.cendrite.application.contracts.repositories

import com.cendrite.domain.encryption.GroupEpochKey
import com.cendrite.domain.encryption.GroupWriteKey
import com.cendrite.domain.encryption.PendingGroupWriteKey

interface IGroupKeyRepository {
    suspend fun saveWriteKey(writeKey: GroupWriteKey)

    suspend fun getWriteKey(groupId: String): GroupWriteKey?

    suspend fun savePendingWriteKey(writeKey: PendingGroupWriteKey)

    suspend fun getPendingWriteKey(groupId: String): PendingGroupWriteKey?

    suspend fun deletePendingWriteKey(groupId: String)

    suspend fun saveEpochKey(epochKey: GroupEpochKey)

    suspend fun getEpochKey(groupId: String, epoch: Long): GroupEpochKey?

    suspend fun getEpochKeys(groupId: String): List<GroupEpochKey>

    suspend fun deleteForGroup(groupId: String)

    suspend fun deleteAll()
}
