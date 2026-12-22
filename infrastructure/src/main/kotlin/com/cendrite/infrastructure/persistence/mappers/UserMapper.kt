package com.cendrite.infrastructure.persistence.mappers

import com.cendrite.domain.entities.UserConnectionId
import com.cendrite.infrastructure.persistence.schema.User
import com.cendrite.infrastructure.persistence.schema.User_connection_id
import com.cendrite.domain.aggregates.User as DomainUser

internal fun User.toDomain(connectionIds: List<User_connection_id>): DomainUser =
    DomainUser(
        id = id,
        username = username,
        userTag = user_tag,
        avatarKey = avatar_key,
        displayName = display_name,
        connectionIds = connectionIds.map { it.toDomain() },
    )

private fun User_connection_id.toDomain(): UserConnectionId = UserConnectionId(connection_id, user_id)
