package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.application.contracts.repositories.ILedgerLogRepository
import com.cendrite.domain.entities.LedgerEventRecord
import com.cendrite.domain.enums.LedgerEventStatus
import com.cendrite.infrastructure.persistence.CendriteDatabase
import com.cendrite.infrastructure.persistence.mappers.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

internal class LedgerLogRepository @Inject constructor(
    private val database: CendriteDatabase,
) : ILedgerLogRepository {
    override suspend fun append(records: List<LedgerEventRecord>) = withContext(Dispatchers.IO) {
        database.transaction { records.forEach(::save) }
    }

    override suspend fun getFrom(groupId: String, fromVersion: Long): List<LedgerEventRecord> =
        withContext(Dispatchers.IO) {
            database.ledgerEventRecordQueries.getFrom(groupId, fromVersion).executeAsList().map { it.toDomain() }
        }

    override suspend fun getAll(groupId: String): List<LedgerEventRecord> = getFrom(groupId, 1)

    override suspend fun getLastVersion(groupId: String): Long = withContext(Dispatchers.IO) {
        database.ledgerEventRecordQueries.getLastVersion(groupId).executeAsOneOrNull() ?: 0
    }

    override suspend fun setStatus(
        groupId: String,
        version: Long,
        status: LedgerEventStatus,
        rejectReason: String?,
    ) {
        withContext(Dispatchers.IO) {
            database.ledgerEventRecordQueries.setStatus(status.value.toLong(), rejectReason, groupId, version)
        }
    }

    override suspend fun setVerifiedAuthor(groupId: String, version: Long, userTag: String) {
        withContext(Dispatchers.IO) {
            database.ledgerEventRecordQueries.setVerifiedAuthor(userTag, groupId, version)
        }
    }

    override suspend fun deleteForGroup(groupId: String) {
        withContext(Dispatchers.IO) { database.ledgerEventRecordQueries.deleteByGroupId(groupId) }
    }

    override suspend fun deleteAll() {
        withContext(Dispatchers.IO) { database.ledgerEventRecordQueries.deleteAll() }
    }

    private fun save(record: LedgerEventRecord) {
        database.ledgerEventRecordQueries.save(
            group_id = record.groupId,
            version = record.version,
            previous_hash = record.previousHash,
            payload = record.payload,
            write_key_public = record.writeKeyPublic,
            signature = record.signature,
            hash = record.hash,
            keys_added = Json.encodeToString(record.keysAdded),
            invites_added = Json.encodeToString(record.invitesAdded),
            keys_removed = Json.encodeToString(record.keysRemoved),
            roles_changed = Json.encodeToString(record.rolesChanged),
            status = record.status.value.toLong(),
            reject_reason = record.rejectReason,
            verified_author = record.verifiedAuthor,
        )
    }
}
