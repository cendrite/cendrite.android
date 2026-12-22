package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.application.contracts.repositories.IGroupRepository
import com.cendrite.domain.entities.Group
import com.cendrite.domain.enums.GroupLifecycle
import com.cendrite.domain.enums.MembershipWarning
import com.cendrite.infrastructure.persistence.CendriteDatabase
import com.cendrite.infrastructure.persistence.mappers.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

internal class GroupRepository @Inject constructor(
    private val database: CendriteDatabase,
) : IGroupRepository {
    override suspend fun create(group: Group) = save(group)

    override suspend fun update(group: Group) = save(group)

    override suspend fun setMembershipWarning(groupId: String, warning: MembershipWarning?) {
        withContext(Dispatchers.IO) {
            database.groupRecordQueries.setMembershipWarning(warning?.value?.toLong(), groupId)
        }
    }

    override suspend fun get(groupId: String): Group? = withContext(Dispatchers.IO) {
        database.groupRecordQueries.get(groupId).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun getByLifecycle(lifecycle: GroupLifecycle): List<Group> = withContext(Dispatchers.IO) {
        database.groupRecordQueries.getByLifecycle(lifecycle.value.toLong()).executeAsList().map { it.toDomain() }
    }

    override suspend fun getIds(): List<String> = withContext(Dispatchers.IO) {
        database.groupRecordQueries.getIds().executeAsList()
    }

    override suspend fun deleteAll() {
        withContext(Dispatchers.IO) { database.groupRecordQueries.deleteAll() }
    }

    private suspend fun save(group: Group) {
        withContext(Dispatchers.IO) {
            database.groupRecordQueries.save(
                group_id = group.groupId,
                lifecycle = group.lifecycle.value.toLong(),
                version = group.version,
                head_hash = group.headHash,
                epoch = group.epoch,
                archived = group.archived,
                published_devices_hash = group.publishedDevicesHash,
                pending_start = group.pendingStart?.let { Json.encodeToString(it) },
                membership_warning = group.membershipWarning?.value?.toLong(),
                privilege = group.privilege.value.toLong(),
            )
        }
    }
}
