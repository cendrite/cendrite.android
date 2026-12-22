package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.domain.encryption.GroupEpochKey
import com.cendrite.domain.encryption.GroupWriteKey
import com.cendrite.domain.encryption.PendingGroupWriteKey
import com.cendrite.infrastructure.persistence.TestDatabase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GroupKeyRepositoryTest {
    @get:Rule
    val testDatabase = TestDatabase()

    private val repository by lazy { GroupKeyRepository(testDatabase.database) }

    @Test
    fun saveWriteKeyReplacesTheInviteKey() = runTest {
        repository.saveWriteKey(GroupWriteKey("group", byteArrayOf(1), byteArrayOf(2), isInvite = true))
        assertTrue(repository.getWriteKey("group")!!.isInvite)

        repository.saveWriteKey(GroupWriteKey("group", byteArrayOf(3), byteArrayOf(4)))

        val stored = repository.getWriteKey("group")!!
        assertArrayEquals(byteArrayOf(3), stored.publicKey)
        assertArrayEquals(byteArrayOf(4), stored.privateKey)
        assertEquals(false, stored.isInvite)
    }

    @Test
    fun deletePendingWriteKeyKeepsTheWriteKey() = runTest {
        repository.saveWriteKey(GroupWriteKey("group", byteArrayOf(1), byteArrayOf(2)))
        repository.savePendingWriteKey(PendingGroupWriteKey("group", byteArrayOf(3), byteArrayOf(4)))
        assertArrayEquals(byteArrayOf(4), repository.getPendingWriteKey("group")!!.privateKey)

        repository.deletePendingWriteKey("group")

        assertNull(repository.getPendingWriteKey("group"))
        assertNotNull(repository.getWriteKey("group"))
    }

    @Test
    fun keepsOneKeyPerEpoch() = runTest {
        repository.saveEpochKey(GroupEpochKey("group", 2, byteArrayOf(2)))
        repository.saveEpochKey(GroupEpochKey("group", 1, byteArrayOf(1)))

        assertEquals(listOf(1L, 2L), repository.getEpochKeys("group").map { it.epoch })
        assertArrayEquals(byteArrayOf(2), repository.getEpochKey("group", 2)!!.key)
        assertNull(repository.getEpochKey("group", 3))
    }

    @Test
    fun deleteForGroupKeepsOtherGroups() = runTest {
        listOf("group", "other").forEach {
            repository.saveWriteKey(GroupWriteKey(it, byteArrayOf(1), byteArrayOf(2)))
            repository.savePendingWriteKey(PendingGroupWriteKey(it, byteArrayOf(3), byteArrayOf(4)))
            repository.saveEpochKey(GroupEpochKey(it, 1, byteArrayOf(5)))
        }

        repository.deleteForGroup("group")

        assertNull(repository.getWriteKey("group"))
        assertNull(repository.getPendingWriteKey("group"))
        assertTrue(repository.getEpochKeys("group").isEmpty())
        assertNotNull(repository.getWriteKey("other"))
        assertNotNull(repository.getPendingWriteKey("other"))
        assertEquals(1, repository.getEpochKeys("other").size)
    }
}
