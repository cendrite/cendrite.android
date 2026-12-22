package com.cendrite.infrastructure.persistence.mappers

import com.cendrite.domain.entities.LedgerEventRecord
import com.cendrite.domain.enums.LedgerEventStatus
import com.cendrite.infrastructure.persistence.schema.Ledger_event_record
import kotlinx.serialization.json.Json

internal fun Ledger_event_record.toDomain(): LedgerEventRecord =
    LedgerEventRecord(
        groupId = group_id,
        version = version,
        previousHash = previous_hash,
        payload = payload,
        writeKeyPublic = write_key_public,
        signature = signature,
        hash = hash,
        keysAdded = Json.decodeFromString(keys_added),
        invitesAdded = Json.decodeFromString(invites_added),
        keysRemoved = Json.decodeFromString(keys_removed),
        rolesChanged = Json.decodeFromString(roles_changed),
        status = LedgerEventStatus.fromValue(status.toInt()),
        rejectReason = reject_reason,
        verifiedAuthor = verified_author,
    )
