package com.cendrite.application.contracts.repositories

import com.cendrite.domain.entities.LedgerEventRecord
import com.cendrite.domain.enums.LedgerEventStatus

interface ILedgerLogRepository {
    suspend fun append(records: List<LedgerEventRecord>)

    suspend fun getFrom(groupId: String, fromVersion: Long): List<LedgerEventRecord>

    suspend fun getAll(groupId: String): List<LedgerEventRecord>

    suspend fun getLastVersion(groupId: String): Long

    suspend fun setStatus(groupId: String, version: Long, status: LedgerEventStatus, rejectReason: String? = null)

    suspend fun setVerifiedAuthor(groupId: String, version: Long, userTag: String)

    suspend fun deleteForGroup(groupId: String)

    suspend fun deleteAll()
}
