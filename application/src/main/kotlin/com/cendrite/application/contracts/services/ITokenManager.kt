package com.cendrite.application.contracts.services

import com.cendrite.domain.common.Result

interface ITokenManager {
    suspend fun init(userId: String, deviceId: String): Result<Unit>

    suspend fun refreshTokens(): Result<Unit>

    fun disableAndClear()

    companion object {
        const val DEVICE_REVOKED_CODE = "device.revoked"
    }
}
