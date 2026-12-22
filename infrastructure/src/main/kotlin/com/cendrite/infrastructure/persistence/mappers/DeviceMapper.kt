package com.cendrite.infrastructure.persistence.mappers

import com.cendrite.infrastructure.persistence.schema.Device
import com.cendrite.domain.entities.Device as DomainDevice

internal fun Device.toDomain(): DomainDevice =
    DomainDevice(
        id = id,
        connectionId = connection_id,
        privateKey = private_key,
        publicKey = public_key,
    )
