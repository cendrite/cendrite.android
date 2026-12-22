package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.domain.entities.Device
import com.cendrite.infrastructure.persistence.TestDatabase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class DeviceRepositoryTest {
    @get:Rule
    val testDatabase = TestDatabase()

    private val repository by lazy { DeviceRepository(testDatabase.database) }

    @Test
    fun createStoresTheDevice() = runTest {
        repository.create(Device("device", "connection", "private", "public"))

        val stored = repository.get()!!

        assertEquals("device", stored.id)
        assertEquals("connection", stored.connectionId)
        assertEquals("private", stored.privateKey)
        assertEquals("public", stored.publicKey)
    }

    @Test
    fun deleteRemovesTheDevice() = runTest {
        repository.create(Device("device", "connection", "private", "public"))

        repository.delete()

        assertNull(repository.get())
    }
}
