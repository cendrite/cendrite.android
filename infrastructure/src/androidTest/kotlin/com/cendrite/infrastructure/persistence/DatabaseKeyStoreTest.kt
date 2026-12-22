package com.cendrite.infrastructure.persistence

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test

class DatabaseKeyStoreTest {
    @get:Rule
    val testDatabase = TestDatabase()

    @Test
    fun returnsTheSameKeyEveryTime() {
        val created = DatabaseKeyStore(testDatabase.keyFile, testDatabase.keyAlias).getOrCreateKey()
        val read = DatabaseKeyStore(testDatabase.keyFile, testDatabase.keyAlias).getOrCreateKey()

        assertEquals(32, created.size)
        assertArrayEquals(created, read)
    }

    @Test
    fun storesTheKeyWrapped() {
        val key = DatabaseKeyStore(testDatabase.keyFile, testDatabase.keyAlias).getOrCreateKey()

        val stored = testDatabase.keyFile.readBytes().toList()

        assertFalse(stored.windowed(key.size).any { it == key.toList() })
    }

    @Test
    fun failsWhenTheWrappingKeyIsGone() {
        val keyStore = DatabaseKeyStore(testDatabase.keyFile, testDatabase.keyAlias)
        keyStore.getOrCreateKey()
        testDatabase.deleteWrappingKey()

        assertThrows(IllegalStateException::class.java) { keyStore.getOrCreateKey() }
    }
}
