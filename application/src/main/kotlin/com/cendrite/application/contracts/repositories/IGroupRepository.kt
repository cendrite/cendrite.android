package com.cendrite.application.contracts.repositories

import com.cendrite.domain.entities.Group
import com.cendrite.domain.enums.GroupLifecycle
import com.cendrite.domain.enums.MembershipWarning

interface IGroupRepository {
    suspend fun create(group: Group)

    suspend fun update(group: Group)

    suspend fun setMembershipWarning(groupId: String, warning: MembershipWarning?)

    suspend fun get(groupId: String): Group?

    suspend fun getByLifecycle(lifecycle: GroupLifecycle): List<Group>

    suspend fun getIds(): List<String>

    suspend fun deleteAll()
}
