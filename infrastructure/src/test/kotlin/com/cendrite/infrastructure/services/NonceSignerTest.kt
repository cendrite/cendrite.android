package com.cendrite.infrastructure.services

import com.cendrite.application.contracts.repositories.IDeviceRepository
import com.cendrite.domain.entities.Device
import com.cendrite.infrastructure.crypto.AccountKey
import com.cendrite.infrastructure.crypto.Ed25519
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class NonceSignerTest {
    private val nonceSigner = NonceSigner(FakeDeviceRepository(Device("device", "connection", PRIVATE_KEY, PUBLIC_KEY)))
    private val accountPublicKey = toBase64(AccountKey().deriveAccountKey(List(11) { "abandon" } + "about").publicKey)

    @Test
    fun `signs the nonce like desktop`() = runTest {
        assertEquals(
            "9SJi4bI6aG8lqKnEqeiO6p+WBIKGqYI+7LMBnw1sqxbExJI/APfONJVByLPDmxsPWSD4gFVXvPbhDJmg3fGKCA==",
            nonceSigner.signNonce(toBase64(ByteArray(32) { it.toByte() })),
        )
    }

    @Test
    fun `signs the device approval like desktop`() = runTest {
        val signalIdentityKey = toBase64(byteArrayOf(5) + ByteArray(32) { 9 })

        assertEquals(
            "/9/32zXa6dcknX1PzA54sWXAtFOEpLKxijgKwr5m3YNiaAGWXVRzm7B6fs19QNXq01K7d+qYA9ZHkr1PzbZVBQ==",
            nonceSigner.signDeviceApproval(accountPublicKey, PUBLIC_KEY, signalIdentityKey),
        )
    }

    @Test
    fun `signs the account rotation like desktop`() = runTest {
        val newPhrase = "legal winner thank year wave sausage worth useful legal winner thank yellow".split(" ")
        val newAccountPublicKey = toBase64(AccountKey().deriveAccountKey(newPhrase).publicKey)

        assertEquals(
            "WI9b5gVU8PFUkjUCZdAF8quVhFvTBFOM8WNwG34p56KD6Gymjg/SGefLI8a30hNWfcDlIS+rlTXwbkrlEYL2Bg==",
            nonceSigner.signAccountRotation(accountPublicKey, newAccountPublicKey),
        )
    }

    @Test
    fun `generates new device keys every time`() {
        val keys = nonceSigner.generateDeviceKeys()
        val publicKey = Base64.getDecoder().decode(keys.publicKey)
        val privateKey = Base64.getDecoder().decode(keys.privateKey)

        assertEquals(64, privateKey.size)
        assertArrayEquals(publicKey, privateKey.copyOfRange(32, 64))
        assertArrayEquals(publicKey, Ed25519.publicKeyFromSeed(privateKey.copyOf(32)))
        assertNotEquals(keys.privateKey, nonceSigner.generateDeviceKeys().privateKey)
    }

    @Test
    fun `fails to sign without a device`() = runTest {
        val result = runCatching { NonceSigner(FakeDeviceRepository(null)).signNonce("") }

        assertTrue(result.exceptionOrNull() is IllegalStateException)
    }

    private fun toBase64(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    private class FakeDeviceRepository(private val device: Device?) : IDeviceRepository {
        override suspend fun create(device: Device) = error("Not used")

        override suspend fun get(): Device? = device

        override suspend fun delete() = error("Not used")
    }

    private companion object {
        const val PUBLIC_KEY = "6kpsY+KcUgq+9VB7Ey7F+ZVHdq6+vnuSQh7qaRRG0iw="
        const val PRIVATE_KEY =
            "BwcHBwcHBwcHBwcHBwcHBwcHBwcHBwcHBwcHBwcHBwfqSmxj4pxSCr71UHsTLsX5lUd2rr6+e5JCHuppFEbSLA=="
    }
}
