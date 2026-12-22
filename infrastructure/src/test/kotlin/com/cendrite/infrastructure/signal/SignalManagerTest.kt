package com.cendrite.infrastructure.signal

import com.cendrite.application.contracts.services.ConnectionState
import com.cendrite.application.contracts.services.ITokenManager
import com.cendrite.domain.common.Error
import com.cendrite.domain.common.ErrorType
import com.cendrite.infrastructure.services.FakeNonceSigner
import com.cendrite.infrastructure.services.FakeTokenProvider
import com.cendrite.infrastructure.services.TokenManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class SignalManagerTest {
    private val relay = FakeRelay()
    private val handler = FakeHubHandler()
    private val tokenProvider = FakeTokenProvider()
    private val tokenManager = TokenManager(tokenProvider, FakeNonceSigner())
    private val signalManager =
        SignalManager(HubConnectionFactory(relay.url, tokenManager), setOf(handler), retryIntervalMs = 20)

    @After
    fun stop() = runBlocking<Unit> {
        signalManager.disconnect()
        relay.close()
    }

    @Test
    fun `connects to both hubs with the token`() = runBlocking<Unit> {
        signIn()

        connect()

        assertEquals(HubKey.entries.toSet(), relay.connections.toSet())
        assertEquals(listOf("Bearer jwt-1", "Bearer jwt-1"), relay.tokens)
    }

    @Test
    fun `connecting twice opens one connection for each hub`() = runBlocking<Unit> {
        signIn()
        connect()

        signalManager.connect()
        delay(100)

        assertEquals(2, relay.connections.size)
    }

    @Test
    fun `passes messages to the handler of the hub`() = runBlocking<Unit> {
        signIn()
        connect()

        relay.send(HubKey.Messaging, """{"type":1,"target":"ReceiveMessage","arguments":["hello"]}""")

        waitUntil { handler.received == listOf("hello") }
    }

    @Test
    fun `reconnects a dropped hub and keeps one handler active`() = runBlocking<Unit> {
        signIn()
        connect()

        relay.drop(HubKey.Messaging)
        waitUntil { relay.connections.count { it == HubKey.Messaging } == 2 }
        waitFor(ConnectionState.Connected)

        assertEquals(1, relay.connections.count { it == HubKey.ChangeEvents })
        assertEquals(1, handler.active.get())
        relay.send(HubKey.Messaging, """{"type":1,"target":"ReceiveMessage","arguments":["again"]}""")
        waitUntil { handler.received == listOf("again") }
    }

    @Test
    fun `reconnects with a new token when the old one has expired`() = runBlocking<Unit> {
        signIn()
        connect()
        tokenProvider.expiresAt = Instant.now()
        tokenManager.refreshTokens()
        tokenProvider.expiresAt = Instant.now().plusSeconds(900)

        relay.drop(HubKey.Messaging)
        waitUntil { relay.tokens.size == 3 }

        assertEquals("Bearer jwt-3", relay.tokens.last())
    }

    @Test
    fun `keeps trying until the relay is back`() = runBlocking<Unit> {
        signIn()
        relay.available = false
        signalManager.connect()
        delay(100)
        assertEquals(ConnectionState.Connecting, signalManager.connectionState.value)

        relay.available = true

        waitFor(ConnectionState.Connected)
    }

    @Test
    fun `stops when the relay says the device is revoked`() = runBlocking<Unit> {
        signIn()
        connect()

        relay.send(HubKey.Messaging, """{"type":7,"error":"Connection closed with an error. HubException: client.revoked"}""")

        waitFor(ConnectionState.Revoked)
        delay(100)
        assertEquals(2, relay.connections.size)
        assertEquals(0, handler.active.get())
    }

    @Test
    fun `stops when the token is refused because the device is revoked`() = runBlocking<Unit> {
        tokenManager.init("user", "device")
        tokenManager.disableAndClear()
        tokenProvider.nonceError = Error(ITokenManager.DEVICE_REVOKED_CODE, ErrorType.Forbidden)
        tokenManager.init("user", "device")

        signalManager.connect()

        waitFor(ConnectionState.Revoked)
        assertEquals(0, relay.connections.size)
    }

    @Test
    fun `disconnect stops reconnecting and can connect again`() = runBlocking<Unit> {
        signIn()
        connect()

        signalManager.disconnect()
        delay(100)

        assertEquals(ConnectionState.Disconnected, signalManager.connectionState.value)
        assertEquals(2, relay.connections.size)
        assertEquals(0, handler.active.get())

        connect()
        assertEquals(4, relay.connections.size)
    }

    private suspend fun signIn() {
        tokenManager.init("user", "device")
    }

    private suspend fun connect() {
        signalManager.connect()
        waitFor(ConnectionState.Connected)
    }

    private suspend fun waitFor(state: ConnectionState) =
        withTimeout(TIMEOUT_MS) { signalManager.connectionState.first { it == state } }

    private suspend fun waitUntil(condition: () -> Boolean) = withTimeout(TIMEOUT_MS) {
        while (!condition()) delay(5)
    }

    private companion object {
        const val TIMEOUT_MS = 5_000L
    }
}
