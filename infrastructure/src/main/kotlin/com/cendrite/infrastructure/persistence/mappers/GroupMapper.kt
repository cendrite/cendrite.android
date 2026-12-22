package com.cendrite.infrastructure.persistence.mappers

import com.cendrite.domain.encryption.GroupEpochKey
import com.cendrite.domain.encryption.GroupWriteKey
import com.cendrite.domain.encryption.PendingGroupWriteKey
import com.cendrite.domain.entities.Group
import com.cendrite.domain.enums.ChatPrivileges
import com.cendrite.domain.enums.GroupLifecycle
import com.cendrite.domain.enums.MembershipWarning
import com.cendrite.infrastructure.persistence.schema.Group_epoch_key
import com.cendrite.infrastructure.persistence.schema.Group_record
import com.cendrite.infrastructure.persistence.schema.Group_write_key
import com.cendrite.infrastructure.persistence.schema.Pending_group_write_key
import kotlinx.serialization.json.Json

internal fun Group_record.toDomain(): Group =
    Group(
        groupId = group_id,
        lifecycle = GroupLifecycle.fromValue(lifecycle.toInt()),
        version = version,
        headHash = head_hash,
        epoch = epoch,
        archived = archived,
        publishedDevicesHash = published_devices_hash,
        pendingStart = pending_start?.let { Json.decodeFromString(it) },
        membershipWarning = membership_warning?.let { MembershipWarning.fromValue(it.toInt()) },
        privilege = ChatPrivileges.fromValue(privilege.toInt()),
    )

internal fun Group_write_key.toDomain(): GroupWriteKey = GroupWriteKey(group_id, public_key, private_key, is_invite)

internal fun Pending_group_write_key.toDomain(): PendingGroupWriteKey =
    PendingGroupWriteKey(group_id, public_key, private_key)

internal fun Group_epoch_key.toDomain(): GroupEpochKey = GroupEpochKey(group_id, epoch, key)
