package com.cendrite.infrastructure.signal

import com.microsoft.signalr.HubConnection

internal interface IHubHandler {
    val key: HubKey

    fun initialize(connection: HubConnection)

    fun dispose()
}
