package com.cendrite.infrastructure.signal

import com.microsoft.signalr.HubConnection
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

internal class FakeHubHandler : IHubHandler {
    override val key = HubKey.Messaging

    val received = CopyOnWriteArrayList<String>()
    val active = AtomicInteger()

    override fun initialize(connection: HubConnection) {
        active.incrementAndGet()
        connection.on(HubMethods.RECEIVE_MESSAGE, { message -> received.add(message) }, String::class.java)
    }

    override fun dispose() {
        active.decrementAndGet()
    }
}
