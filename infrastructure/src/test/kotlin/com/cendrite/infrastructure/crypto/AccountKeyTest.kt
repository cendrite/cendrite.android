package com.cendrite.infrastructure.crypto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountKeyTest {
    private val accountKey = AccountKey()
    private val phrase = List(11) { "abandon" } + "about"
    private val otherPhrase = "legal winner thank year wave sausage worth useful legal winner thank yellow".split(" ")
    private val challenge = ByteArray(32) { it.toByte() }

    @Test
    fun `generates a valid 12-word phrase`() {
        val words = accountKey.generateRecoveryPhrase()

        assertEquals(12, words.size)
        assertTrue(accountKey.isValidRecoveryPhrase(words))
        assertNotEquals(words, accountKey.generateRecoveryPhrase())
    }

    @Test
    fun `uses the BIP39 word list`() {
        val words = accountKey.getRecoveryWordlist()

        assertEquals(2048, words.toSet().size)
        assertEquals("abandon", words.first())
        assertEquals("zoo", words.last())
    }

    @Test
    fun `accepts and rejects the same phrases as desktop`() {
        assertTrue(accountKey.isValidRecoveryPhrase(phrase))
        assertTrue(accountKey.isValidRecoveryPhrase(List(23) { "abandon" } + "art"))

        assertFalse(accountKey.isValidRecoveryPhrase(List(12) { "abandon" }))
        assertFalse(accountKey.isValidRecoveryPhrase(phrase.dropLast(1) + "About"))
        assertFalse(accountKey.isValidRecoveryPhrase(phrase.dropLast(1) + "cendrite"))
        assertFalse(accountKey.isValidRecoveryPhrase(phrase.dropLast(1) + " about"))
        assertFalse(accountKey.isValidRecoveryPhrase(phrase.dropLast(1)))
        assertFalse(accountKey.isValidRecoveryPhrase(emptyList()))
    }

    @Test
    fun `derives the same account key as desktop`() {
        val keyPair = accountKey.deriveAccountKey(phrase)

        assertEquals("c130111f32157063ed8a361f671af350c49c2fd37e166005642238eab8890be6", toHex(keyPair.publicKey))
        assertEquals(
            "ea5dcf7fa24faafc88d70f1a84165f524627c813faf1a634079368fd5c2eb1c9" +
                "c130111f32157063ed8a361f671af350c49c2fd37e166005642238eab8890be6",
            toHex(keyPair.secretKey),
        )
        assertEquals(
            "7834271079fab0b9be61c9e362d7a41a72de9db47969317f30ccd0230315a7ed",
            toHex(accountKey.deriveAccountKey(otherPhrase).publicKey),
        )
    }

    @Test
    fun `signs the signup challenge like desktop`() {
        assertEquals(
            "6wa5xt7rm5U/HnysFABkk5JXV/kz2CqTrjnJkg9l6N0jdf3PvRp7OXccvvIBni/f+4Uj9lSLSArTEaOOyk4WAA==",
            accountKey.signSignupChallenge(accountKey.deriveAccountKey(phrase), challenge),
        )
    }

    @Test
    fun `signs the recovery challenge like desktop`() {
        assertEquals(
            "3q9gKoJPlHNupwv72dv1EKhLqaSSWxoy4L56b13Pu6FNu8c7YEkVWaULCaO2Qfueoa2g2uxInIZ9ZfCj1ko2Bw==",
            accountKey.signRecoveryChallenge(accountKey.deriveAccountKey(phrase), challenge),
        )
    }

    @Test
    fun `signs the device approval like desktop`() {
        val devicePublicKey = Ed25519.publicKeyFromSeed(ByteArray(32) { 7 })
        val signalIdentityKey = byteArrayOf(5) + ByteArray(32) { 9 }

        assertEquals(
            "NegHzPTtxG0DuSU8G/FSH1YuAKZm6tHGDqJMA197HDblG3J93oqIec8B90TT6dVDUQbdV/jqcAPQEpiMfgmAAg==",
            accountKey.signDeviceApproval(accountKey.deriveAccountKey(phrase), devicePublicKey, signalIdentityKey),
        )
    }

    @Test
    fun `signs the account rotation like desktop`() {
        val oldKey = accountKey.deriveAccountKey(phrase)
        val newKey = accountKey.deriveAccountKey(otherPhrase)

        assertEquals(
            "KoeEVxxzLrAm6Pc09/AHc1/h/6zdb7ko4b2E6TCIaDnaoGOSgrvGuxQ/VIlZ8bj1xIxnhaB/EofmBPK/EcQQDQ==",
            accountKey.signAccountRotation(newKey, oldKey.publicKey),
        )
    }

    private fun toHex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }
}
