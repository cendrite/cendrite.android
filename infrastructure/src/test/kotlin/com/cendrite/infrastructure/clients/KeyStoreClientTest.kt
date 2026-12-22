package com.cendrite.infrastructure.clients

import com.cendrite.application.contracts.providers.CreatePreKeyBundleRequest
import com.cendrite.application.contracts.providers.PublicPreKey
import com.cendrite.domain.common.Error
import com.cendrite.domain.common.Result
import com.cendrite.infrastructure.clients.apis.IKeyStoreApi
import com.cendrite.infrastructure.clients.base.ApiClient
import com.cendrite.infrastructure.clients.base.TokenAuthenticator
import com.cendrite.infrastructure.clients.base.TokenInterceptor
import com.cendrite.infrastructure.services.FakeNonceSigner
import com.cendrite.infrastructure.services.FakeTokenProvider
import com.cendrite.infrastructure.services.TokenManager
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Instant

class KeyStoreClientTest {
    private val server = MockWebServer()
    private val tokenManager = TokenManager(FakeTokenProvider(), FakeNonceSigner())
    private lateinit var client: KeyStoreClient

    @Before
    fun start() {
        server.start()
        runBlocking { tokenManager.init("user", "device") }
        val httpClient = OkHttpClient.Builder()
            .addInterceptor(TokenInterceptor(tokenManager))
            .authenticator(TokenAuthenticator(tokenManager))
            .build()
        client = KeyStoreClient(ApiClient(server.url("/api/keys/").toString(), IKeyStoreApi::class.java, httpClient))
    }

    @After
    fun stop() = server.close()

    @Test
    fun `createKeyBundle sends the bundle with the token`() = runBlocking {
        server.enqueue(MockResponse())

        assertEquals(Result.ok(), client.createKeyBundle(createRequest()))

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/keys/", request.target)
        assertEquals("Bearer jwt-1", request.headers["Authorization"])
        assertEquals(
            """{"accessKey":"connection","identityKey":"identity","registrationId":1234,"signedPreKeyId":5,""" +
                """"signedPreKeyPublic":"signed","signedPreKeySignature":"signature",""" +
                """"signedPreKeyTimestamp":"2026-12-22T14:00:00Z","preKeys":[{"keyId":6,"publicKey":"pre"}],""" +
                """"kyberPreKeyId":5,"kyberPreKeyPublic":"kyber","kyberPreKeySignature":"kyberSignature"}""",
            request.body?.utf8(),
        )
    }

    @Test
    fun `accepts an empty response`() = runBlocking {
        server.enqueue(MockResponse(204))

        assertEquals(Result.ok(), client.createKeyBundle(createRequest()))
    }

    @Test
    fun `an expired token is refreshed and the request sent again`() = runBlocking {
        server.enqueue(MockResponse(401))
        server.enqueue(MockResponse())

        assertEquals(Result.ok(), client.createKeyBundle(createRequest()))

        assertEquals("Bearer jwt-1", server.takeRequest().headers["Authorization"])
        assertEquals("Bearer jwt-2", server.takeRequest().headers["Authorization"])
    }

    @Test
    fun `a token refused twice is not tried a third time`() = runBlocking {
        repeat(3) { server.enqueue(MockResponse(401)) }

        assertEquals(Result.fail(Error.unauthorized()), client.createKeyBundle(createRequest()))

        assertEquals(2, server.requestCount)
    }

    private fun createRequest(): CreatePreKeyBundleRequest =
        CreatePreKeyBundleRequest(
            accessKey = "connection",
            identityKey = "identity",
            registrationId = 1234,
            signedPreKeyId = 5,
            signedPreKeyPublic = "signed",
            signedPreKeySignature = "signature",
            signedPreKeyTimestamp = Instant.parse("2026-12-22T14:00:00Z"),
            preKeys = listOf(PublicPreKey(6, "pre")),
            kyberPreKeyId = 5,
            kyberPreKeyPublic = "kyber",
            kyberPreKeySignature = "kyberSignature",
        )
}
