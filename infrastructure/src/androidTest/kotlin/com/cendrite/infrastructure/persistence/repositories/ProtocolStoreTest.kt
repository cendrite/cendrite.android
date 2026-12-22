package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.domain.encryption.EcPreKey
import com.cendrite.domain.encryption.IdentityCache
import com.cendrite.domain.encryption.IdentityKeys
import com.cendrite.domain.encryption.KyberPreKey
import com.cendrite.domain.encryption.PinnedAccountKey
import com.cendrite.domain.encryption.SessionRecord
import com.cendrite.domain.encryption.SignedPreKey
import com.cendrite.infrastructure.persistence.TestDatabase
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class ProtocolStoreTest {
    @get:Rule
    val testDatabase = TestDatabase()

    private val store by lazy { ProtocolStore(testDatabase.database) }
    private val now = Instant.ofEpochSecond(100)

    @Test
    fun createKeyBundleStoresEveryKey() {
        createKeyBundle()

        val identityKeys = store.getIdentityKeyPair()
        assertEquals(1234L, store.getRegistrationId())
        assertArrayEquals(byteArrayOf(1), identityKeys.identityKeyPublic)
        assertArrayEquals(byteArrayOf(2), identityKeys.identityKeyPrivate)

        val signedPreKey = store.getSignedPreKey(5)!!
        assertArrayEquals(byteArrayOf(3), signedPreKey.publicKey)
        assertArrayEquals(byteArrayOf(4), signedPreKey.privateKey)
        assertArrayEquals(byteArrayOf(5), signedPreKey.signature)
        assertEquals(now, signedPreKey.createdAt)

        val preKey = store.getPreKey(10)!!
        assertArrayEquals(byteArrayOf(6), preKey.privateKey)
        assertArrayEquals(byteArrayOf(7), preKey.publicKey)
        assertArrayEquals(byteArrayOf(8), store.getKyberPreKey(20)!!.record)
    }

    @Test
    fun getIdentityKeyPairFailsWithoutKeys() {
        assertThrows(IllegalStateException::class.java) { store.getIdentityKeyPair() }
    }

    @Test
    fun getMaxPreKeyIdFollowsTheStoredKeys() {
        assertNull(store.getMaxPreKeyId())

        store.storePreKeys(listOf(createPreKey(3), createPreKey(7), createPreKey(5)))
        assertEquals(7L, store.getMaxPreKeyId())

        store.deletePreKey(7)
        assertNull(store.getPreKey(7))
        assertEquals(5L, store.getMaxPreKeyId())
    }

    @Test
    fun storeSessionReplacesTheSession() {
        store.storeSession(SessionRecord("address", byteArrayOf(1)))
        store.storeSession(SessionRecord("address", byteArrayOf(2)))

        assertArrayEquals(byteArrayOf(2), store.getSession("address")!!.record)
        assertNull(store.getSession("other"))
    }

    @Test
    fun getUntrustedIdentitiesSkipsTrustedOnes() {
        store.saveIdentity(IdentityCache("trusted", byteArrayOf(1), true, now))
        store.saveIdentity(IdentityCache("untrusted", byteArrayOf(2), false, now))

        val untrusted = store.getUntrustedIdentities().single()

        assertEquals("untrusted", untrusted.encodedAddress)
        assertArrayEquals(byteArrayOf(2), untrusted.identityKeyPublic)
        assertTrue(store.getIdentityCache("trusted")!!.trusted)
    }

    @Test
    fun savePinnedAccountKeyReplacesThePin() {
        store.savePinnedAccountKey(PinnedAccountKey("tag", "old", now))
        store.savePinnedAccountKey(PinnedAccountKey("tag", "new", now.plusSeconds(1)))

        val pinned = store.getPinnedAccountKey("tag")!!

        assertEquals("new", pinned.accountPublicKey)
        assertEquals(now.plusSeconds(1), pinned.timestamp)
    }

    @Test
    fun aFailedTransactionRestoresTheSession() {
        store.storeSession(SessionRecord("address", byteArrayOf(1)))

        assertThrows(IllegalStateException::class.java) {
            testDatabase.database.transaction {
                store.storeSession(SessionRecord("address", byteArrayOf(2)))
                error("failed")
            }
        }

        assertArrayEquals(byteArrayOf(1), store.getSession("address")!!.record)
    }

    @Test
    fun deleteAllRemovesEveryKey() {
        createKeyBundle()
        store.storeSession(SessionRecord("address", byteArrayOf(1)))
        store.saveIdentity(IdentityCache("address", byteArrayOf(1), true, now))
        store.savePinnedAccountKey(PinnedAccountKey("tag", "key", now))
        assertNotNull(store.getSignedPreKey(5))

        store.deleteAll()

        assertThrows(IllegalStateException::class.java) { store.getIdentityKeyPair() }
        assertNull(store.getSignedPreKey(5))
        assertNull(store.getPreKey(10))
        assertNull(store.getKyberPreKey(20))
        assertNull(store.getSession("address"))
        assertNull(store.getIdentityCache("address"))
        assertNull(store.getPinnedAccountKey("tag"))
    }

    private fun createKeyBundle() = store.createKeyBundle(
        identityKeys = IdentityKeys(1, 1234, byteArrayOf(1), byteArrayOf(2)),
        signedPreKey = SignedPreKey(5, byteArrayOf(3), byteArrayOf(4), byteArrayOf(5), now),
        ecPreKeys = listOf(EcPreKey(id = 10, privateKey = byteArrayOf(6), publicKey = byteArrayOf(7))),
        kyberPreKey = KyberPreKey(20, byteArrayOf(8)),
    )

    private fun createPreKey(id: Long): EcPreKey = EcPreKey(id, byteArrayOf(1), byteArrayOf(2))
}
