package com.cendrite.application.contracts.services

import kotlinx.coroutines.flow.StateFlow

interface ISignalManager {
    val connectionState: StateFlow<ConnectionState>

    fun connect()

    suspend fun disconnect()
}
