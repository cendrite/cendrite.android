package com.cendrite.domain.aggregates

import com.cendrite.domain.entities.UserConnectionId

class User(
    val id: String,
    val username: String,
    val userTag: String,
    avatarKey: String?,
    displayName: String?,
    connectionIds: List<UserConnectionId> = emptyList(),
) {
    var avatarKey: String? = avatarKey
        private set

    var displayName: String? = displayName
        private set

    var connectionIds: List<UserConnectionId> = connectionIds
        private set

    fun setAvatar(avatarKey: String) {
        this.avatarKey = avatarKey
    }

    fun removeAvatar() {
        avatarKey = null
    }

    fun changeDisplayName(displayName: String) {
        this.displayName = displayName
    }

    fun addConnectionId(connectionId: String) {
        if (connectionIds.any { it.connectionId == connectionId }) return

        connectionIds = connectionIds + UserConnectionId(connectionId, id)
    }

    fun removeConnectionId(connectionId: String) {
        connectionIds = connectionIds.filter { it.connectionId != connectionId }
    }
}
