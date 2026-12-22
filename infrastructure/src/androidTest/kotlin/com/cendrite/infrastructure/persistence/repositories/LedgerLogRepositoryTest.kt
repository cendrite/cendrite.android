package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.domain.entities.LedgerEventRecord
import com.cendrite.domain.enums.LedgerEventStatus
import com.cendrite.domain.enums.WriteKeyRole
import com.cendrite.domain.protocol.KeyGrant
import com.cendrite.infrastructure.persistence.TestDatabase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LedgerLogRepositoryTest {
    @get:Rule
    val testDatabase = TestDatabase()

    private val repository by lazy { LedgerLogRepository(testDatabase.database) }

    @Test
    fun appendStoresEveryField() = runTest {
        repository.append(listOf(createRecord("group", 1)))

        val stored = repository.getAll("group").single()

        assertArrayEquals(byteArrayOf(1), stored.previousHash)
        assertArrayEquals(byteArrayOf(2), stored.payload)
        assertArrayEquals(byteArrayOf(3), stored.writeKeyPublic)
        assertArrayEquals(byteArrayOf(4), stored.signature)
        assertArrayEquals(byteArrayOf(5), stored.hash)
        assertEquals(listOf("added"), stored.keysAdded)
        assertEquals("invite", stored.invitesAdded.single().publicKey)
        assertEquals(WriteKeyRole.Writer, stored.invitesAdded.single().role)
        assertEquals(listOf("removed"), stored.keysRemoved)
        assertEquals(WriteKeyRole.Owner, stored.rolesChanged.single().role)
        assertEquals(LedgerEventStatus.Applied, stored.status)
        assertNull(stored.rejectReason)
        assertNull(stored.verifiedAuthor)
    }

    @Test
    fun getFromReturnsLaterVersionsInOrder() = runTest {
        repository.append(listOf(createRecord("group", 3), createRecord("group", 1), createRecord("group", 2)))
        repository.append(listOf(createRecord("other", 9)))

        assertEquals(listOf(2L, 3L), repository.getFrom("group", 2).map { it.version })
        assertEquals(3L, repository.getLastVersion("group"))
        assertEquals(0L, repository.getLastVersion("missing"))
    }

    @Test
    fun verdictsOnlyChangeTheGivenVersion() = runTest {
        repository.append(listOf(createRecord("group", 1), createRecord("group", 2)))

        repository.setStatus("group", 2, LedgerEventStatus.Rejected, "not allowed")
        repository.setVerifiedAuthor("group", 2, "tag")

        val (first, second) = repository.getAll("group")
        assertEquals(LedgerEventStatus.Applied, first.status)
        assertNull(first.verifiedAuthor)
        assertEquals(LedgerEventStatus.Rejected, second.status)
        assertEquals("not allowed", second.rejectReason)
        assertEquals("tag", second.verifiedAuthor)
    }

    @Test
    fun deleteForGroupKeepsOtherGroups() = runTest {
        repository.append(listOf(createRecord("group", 1), createRecord("other", 1)))

        repository.deleteForGroup("group")

        assertTrue(repository.getAll("group").isEmpty())
        assertEquals(1, repository.getAll("other").size)
    }

    private fun createRecord(groupId: String, version: Long): LedgerEventRecord =
        LedgerEventRecord(
            groupId = groupId,
            version = version,
            previousHash = byteArrayOf(1),
            payload = byteArrayOf(2),
            writeKeyPublic = byteArrayOf(3),
            signature = byteArrayOf(4),
            hash = byteArrayOf(5),
            keysAdded = listOf("added"),
            invitesAdded = listOf(KeyGrant("invite", WriteKeyRole.Writer)),
            keysRemoved = listOf("removed"),
            rolesChanged = listOf(KeyGrant("role", WriteKeyRole.Owner)),
        )
}
