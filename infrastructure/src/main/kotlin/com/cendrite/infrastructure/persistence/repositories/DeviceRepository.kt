package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.application.contracts.repositories.IDeviceRepository
import com.cendrite.domain.entities.Device
import com.cendrite.infrastructure.persistence.CendriteDatabase
import com.cendrite.infrastructure.persistence.mappers.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class DeviceRepository @Inject constructor(
    private val database: CendriteDatabase,
) : IDeviceRepository {
    override suspend fun create(device: Device) {
        withContext(Dispatchers.IO) {
            database.deviceQueries.insert(device.id, device.connectionId, device.privateKey, device.publicKey)
        }
    }

    override suspend fun get(): Device? = withContext(Dispatchers.IO) {
        database.deviceQueries.get().executeAsOneOrNull()?.toDomain()
    }

    override suspend fun delete() {
        withContext(Dispatchers.IO) { database.deviceQueries.deleteAll() }
    }
}
