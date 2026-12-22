package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.domain.entities.Group
import com.cendrite.domain.entities.PendingGroupStart
import com.cendrite.domain.enums.ChatPrivileges
import com.cendrite.domain.enums.GroupLifecycle
import com.cendrite.domain.enums.MembershipWarning
import com.cendrite.domain.enums.WriteKeyRole
import com.cendrite.domain.protocol.GroupMemberRef
import com.cendrite.domain.protocol.GroupStrapPayload
import com.cendrite.domain.protocol.KeyGrant
import com.cendrite.infrastructure.persistence.TestDatabase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GroupRepositoryTest {
    @get:Rule
    val testDatabase = TestDatabase()

    private val repository by lazy { GroupRepository(testDatabase.database) }

    @Test
    fun createStoresTheDefaults() = runTest {
        repository.create(Group("group"))

        val stored = repository.get("group")!!

        assertEquals(GroupLifecycle.Draft, stored.lifecycle)
        assertEquals(0L, stored.version)
        assertArrayEquals(ByteArray(32), stored.headHash)
        assertEquals(1L, stored.epoch)
        assertFalse(stored.archived)
        assertNull(stored.publishedDevicesHash)
        assertNull(stored.pendingStart)
        assertNull(stored.membershipWarning)
        assertEquals(ChatPrivileges.Member, stored.privilege)
    }

    @Test
    fun updateStoresEveryField() = runTest {
        repository.create(Group("group"))
        val group = repository.get("group")!!
        group.lifecycle = GroupLifecycle.Creating
        group.version = 4
        group.headHash = ByteArray(32) { 1 }
        group.epoch = 2
        group.archived = true
        group.publishedDevicesHash = "devices"
        group.pendingStart = createPendingStart()
        group.membershipWarning = MembershipWarning.Tampered
        group.privilege = ChatPrivileges.Owner

        repository.update(group)

        val stored = repository.get("group")!!
        assertEquals(GroupLifecycle.Creating, stored.lifecycle)
        assertEquals(4L, stored.version)
        assertArrayEquals(ByteArray(32) { 1 }, stored.headHash)
        assertEquals(2L, stored.epoch)
        assertTrue(stored.archived)
        assertEquals("devices", stored.publishedDevicesHash)
        assertEquals(MembershipWarning.Tampered, stored.membershipWarning)
        assertEquals(ChatPrivileges.Owner, stored.privilege)

        val pendingStart = stored.pendingStart!!
        assertEquals("payload", pendingStart.payload)
        assertEquals("signature", pendingStart.signature)
        assertEquals("hash", pendingStart.hash)
        assertEquals(WriteKeyRole.Admin, pendingStart.invites.single().role)
        val strap = pendingStart.straps.getValue("device")
        assertEquals("invite", strap.inviteKeyPrivate)
        assertEquals(listOf("epoch"), strap.epochKeys)
        assertEquals("tag", strap.members.single().userTag)
        assertEquals(ChatPrivileges.Admin, strap.members.single().privilege)
    }

    @Test
    fun getByLifecycleReturnsOnlyMatchingGroups() = runTest {
        repository.create(Group("draft"))
        repository.create(Group("active", lifecycle = GroupLifecycle.Active))

        assertEquals(listOf("active"), repository.getByLifecycle(GroupLifecycle.Active).map { it.groupId })
        assertEquals(setOf("draft", "active"), repository.getIds().toSet())
    }

    @Test
    fun setMembershipWarningCanBeCleared() = runTest {
        repository.create(Group("group"))

        repository.setMembershipWarning("group", MembershipWarning.Tampered)
        assertEquals(MembershipWarning.Tampered, repository.get("group")!!.membershipWarning)

        repository.setMembershipWarning("group", null)
        assertNull(repository.get("group")!!.membershipWarning)
    }

    private fun createPendingStart(): PendingGroupStart {
        val member = GroupMemberRef("tag", "Kris", ChatPrivileges.Admin, null, listOf("write"), emptyList(), listOf("device"))
        val strap = GroupStrapPayload("group", "Group", 1, "head", listOf("epoch"), "invite", listOf(member))

        return PendingGroupStart(
            straps = mapOf("device" to strap),
            payload = "payload",
            signature = "signature",
            hash = "hash",
            invites = listOf(KeyGrant("key", WriteKeyRole.Admin)),
        )
    }
}
