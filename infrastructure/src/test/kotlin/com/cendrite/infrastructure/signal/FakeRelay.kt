package com.cendrite.infrastructure.signal

import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

internal class FakeRelay : AutoCloseable {
    private val server = MockWebServer()
    private val sockets = ConcurrentHashMap<HubKey, WebSocket>()
    val connections = CopyOnWriteArrayList<HubKey>()
    val tokens = CopyOnWriteArrayList<String?>()

    @Volatile
    var available = true

    val url: String
        get() = server.url("/").toString()

    init {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                if (!available) return MockResponse(503)
                if (request.url.encodedPath.endsWith("/negotiate")) return MockResponse(body = NEGOTIATE_RESPONSE)

                val key = HubKey.entries.first { request.url.encodedPath == "/${it.path}" }
                tokens.add(request.headers["Authorization"])
                return MockResponse.Builder().webSocketUpgrade(HubListener(key)).build()
            }
        }
        server.start()
    }

    fun send(key: HubKey, message: String) {
        sockets.getValue(key).send(message + RECORD_SEPARATOR)
    }

    fun drop(key: HubKey) {
        sockets.getValue(key).close(NORMAL_CLOSURE, null)
    }

    override fun close() = server.close()

    private inner class HubListener(private val key: HubKey) : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            sockets[key] = webSocket
        }

        override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
            if (!bytes.utf8().contains("\"protocol\"")) return

            connections.add(key)
            webSocket.send("{}$RECORD_SEPARATOR")
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            webSocket.close(NORMAL_CLOSURE, null)
        }
    }

    private companion object {
        const val RECORD_SEPARATOR = "\u001e"
        const val NORMAL_CLOSURE = 1000
        const val NEGOTIATE_RESPONSE =
            """{"negotiateVersion":1,"connectionId":"id","connectionToken":"token",""" +
                """"availableTransports":[{"transport":"WebSockets","transferFormats":["Text","Binary"]}]}"""
    }
}
