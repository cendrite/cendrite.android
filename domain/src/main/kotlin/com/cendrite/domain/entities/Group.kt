package com.cendrite.domain.entities

import com.cendrite.domain.enums.ChatPrivileges
import com.cendrite.domain.enums.GroupLifecycle
import com.cendrite.domain.enums.MembershipWarning

class Group(
    val groupId: String,
    var lifecycle: GroupLifecycle = GroupLifecycle.Draft,
    var version: Long = 0,
    var headHash: ByteArray = ByteArray(HASH_BYTES),
    var epoch: Long = 1,
    var archived: Boolean = false,
    var publishedDevicesHash: String? = null,
    var pendingStart: PendingGroupStart? = null,
    var membershipWarning: MembershipWarning? = null,
    var privilege: ChatPrivileges = ChatPrivileges.Member,
) {
    private companion object {
        const val HASH_BYTES = 32
    }
}
