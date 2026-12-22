package com.cendrite.infrastructure.services

import com.cendrite.application.contracts.providers.CreatePreKeyBundleRequest
import com.cendrite.application.contracts.providers.IKeyStoreProvider
import com.cendrite.domain.common.Error
import com.cendrite.domain.common.Result
import com.cendrite.infrastructure.persistence.TestDatabase
import com.cendrite.infrastructure.persistence.repositories.ProtocolStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.signal.libsignal.protocol.IdentityKey
import org.signal.libsignal.protocol.IdentityKeyPair
import org.signal.libsignal.protocol.SessionBuilder
import org.signal.libsignal.protocol.SignalProtocolAddress
import org.signal.libsignal.protocol.ecc.ECPublicKey
import org.signal.libsignal.protocol.kem.KEMPublicKey
import org.signal.libsignal.protocol.state.KyberPreKeyRecord
import org.signal.libsignal.protocol.state.PreKeyBundle
import org.signal.libsignal.protocol.state.impl.InMemorySignalProtocolStore
import java.util.Base64

class KeyGeneratorTest {
    @get:Rule
    val testDatabase = TestDatabase()

    private val keyStoreProvider = FakeKeyStoreProvider()
    private val protocolStore by lazy { ProtocolStore(testDatabase.database) }
    private val keyGenerator by lazy { KeyGenerator(keyStoreProvider, protocolStore) }

    @Test
    fun storesTheKeysItUploads() = runTest {
        val identity = keyGenerator.generateIdentity()

        assertTrue(keyGenerator.generateKeyBundle("connection", identity) is Result.Success)

        val request = keyStoreProvider.request!!
        assertEquals("connection", request.accessKey)
        assertEquals(identity.publicKey, request.identityKey)

        val identityKeys = protocolStore.getIdentityKeyPair()
        assertEquals(request.registrationId, identityKeys.registrationId)
        assertArrayEquals(fromBase64(identity.publicKey), identityKeys.identityKeyPublic)
        assertArrayEquals(fromBase64(identity.privateKey), identityKeys.identityKeyPrivate)

        val signedPreKey = protocolStore.getSignedPreKey(request.signedPreKeyId)!!
        assertArrayEquals(fromBase64(request.signedPreKeyPublic), signedPreKey.publicKey)
        assertArrayEquals(fromBase64(request.signedPreKeySignature), signedPreKey.signature)
        assertEquals(request.signedPreKeyTimestamp, signedPreKey.createdAt)

        assertEquals(100, request.preKeys.size)
        assertEquals(List(100) { request.signedPreKeyId + 1 + it }, request.preKeys.map { it.keyId })
        request.preKeys.forEach {
            assertArrayEquals(fromBase64(it.publicKey), protocolStore.getPreKey(it.keyId)!!.publicKey)
        }

        val kyberPreKey = KyberPreKeyRecord(protocolStore.getKyberPreKey(request.kyberPreKeyId)!!.record)
        assertArrayEquals(fromBase64(request.kyberPreKeyPublic), kyberPreKey.keyPair.publicKey.serialize())
    }

    @Test
    fun uploadsABundleOthersCanStartASessionWith() = runTest {
        keyGenerator.generateKeyBundle("connection", keyGenerator.generateIdentity())
        val request = keyStoreProvider.request!!
        val remoteAddress = SignalProtocolAddress("connection", 1)
        val localAddress = SignalProtocolAddress("other", 1)
        val store = InMemorySignalProtocolStore(IdentityKeyPair.generate(), 1)

        SessionBuilder(store, remoteAddress, localAddress).process(
            PreKeyBundle(
                request.registrationId.toInt(),
                1,
                request.preKeys.first().keyId.toInt(),
                ECPublicKey(fromBase64(request.preKeys.first().publicKey)),
                request.signedPreKeyId.toInt(),
                ECPublicKey(fromBase64(request.signedPreKeyPublic)),
                fromBase64(request.signedPreKeySignature),
                IdentityKey(fromBase64(request.identityKey)),
                request.kyberPreKeyId.toInt(),
                KEMPublicKey(fromBase64(request.kyberPreKeyPublic)),
                fromBase64(request.kyberPreKeySignature),
            ),
        )

        assertTrue(store.containsSession(remoteAddress))
    }

    @Test
    fun storesNothingWhenTheUploadFails() = runTest {
        keyStoreProvider.result = Result.fail(Error.failure("offline"))

        val result = keyGenerator.generateKeyBundle("connection", keyGenerator.generateIdentity())

        assertEquals("offline", (result as Result.Failure).error.description)
        assertTrue(runCatching { protocolStore.getIdentityKeyPair() }.isFailure)
        assertNull(protocolStore.getMaxPreKeyId())
    }

    private fun fromBase64(value: String): ByteArray = Base64.getDecoder().decode(value)

    private class FakeKeyStoreProvider : IKeyStoreProvider {
        var request: CreatePreKeyBundleRequest? = null
        var result: Result<Unit> = Result.ok()

        override suspend fun createKeyBundle(request: CreatePreKeyBundleRequest): Result<Unit> {
            this.request = request
            return result
        }
    }
}
