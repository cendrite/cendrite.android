package com.cendrite.application.contracts.repositories

import com.cendrite.domain.entities.Device

interface IDeviceRepository {
    suspend fun create(device: Device)

    suspend fun get(): Device?

    suspend fun delete()
}
