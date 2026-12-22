package com.cendrite.infrastructure.signal

import com.cendrite.application.contracts.services.ConnectionState
import com.cendrite.application.contracts.services.ISignalManager
import com.cendrite.application.contracts.services.ITokenManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withContext

internal class SignalManager(
    private val hubConnectionFactory: HubConnectionFactory,
    private val handlers: Set<IHubHandler>,
    private val retryIntervalMs: Long = RETRY_INTERVAL_MS,
) : ISignalManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val connectedHubs = mutableSetOf<HubKey>()
    private val state = MutableStateFlow(ConnectionState.Disconnected)
    private var connectionJob: Job? = null

    override val connectionState: StateFlow<ConnectionState> = state.asStateFlow()

    @Synchronized
    override fun connect() {
        if (connectionJob?.isActive == true) return

        state.value = ConnectionState.Connecting
        connectionJob = scope.launch { keepHubsConnected() }
    }

    override suspend fun disconnect() {
        takeConnectionJob()?.cancelAndJoin()
        state.value = ConnectionState.Disconnected
    }

    @Synchronized
    private fun takeConnectionJob(): Job? = connectionJob.also { connectionJob = null }

    private suspend fun keepHubsConnected() = coroutineScope {
        val hubs = HubKey.entries.map { key -> async { keepConnectedUntilRevoked(key) } }

        select { hubs.forEach { hub -> hub.onAwait { } } }
        hubs.forEach { it.cancelAndJoin() }
        state.value = ConnectionState.Revoked
    }

    private suspend fun keepConnectedUntilRevoked(key: HubKey) {
        while (!connectUntilClosed(key).isRevoked()) delay(retryIntervalMs)
    }

    private suspend fun connectUntilClosed(key: HubKey): Exception? {
        val connection = hubConnectionFactory.create(key)
        val hubHandlers = handlers.filter { it.key == key }
        val closed = CompletableDeferred<Exception?>()
        connection.onClosed { closed.complete(it) }
        hubHandlers.forEach { it.initialize(connection) }

        return try {
            connection.start().await()
            setHubConnected(key, true)
            closed.await()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            exception
        } finally {
            withContext(NonCancellable) {
                setHubConnected(key, false)
                hubHandlers.forEach { it.dispose() }
                runCatching { connection.stop().await() }
            }
        }
    }

    @Synchronized
    private fun setHubConnected(key: HubKey, connected: Boolean) {
        if (connected) connectedHubs.add(key) else connectedHubs.remove(key)

        state.value =
            if (connectedHubs.size == HubKey.entries.size) ConnectionState.Connected else ConnectionState.Connecting
    }

    private fun Exception?.isRevoked(): Boolean {
        val tokenError = generateSequence<Throwable>(this) { it.cause }.filterIsInstance<HubTokenException>().firstOrNull()

        return tokenError?.error?.code == ITokenManager.DEVICE_REVOKED_CODE ||
            this?.message?.contains(REVOKED_CLOSE_REASON) == true
    }

    private companion object {
        const val RETRY_INTERVAL_MS = 5_000L
        const val REVOKED_CLOSE_REASON = "client.revoked"
    }
}
