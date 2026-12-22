package com.cendrite.infrastructure.clients

import com.cendrite.application.contracts.providers.GetNonceRequest
import com.cendrite.application.contracts.providers.VerifyNonceRequest
import com.cendrite.domain.common.Error
import com.cendrite.domain.common.ErrorType
import com.cendrite.domain.common.Result
import com.cendrite.infrastructure.clients.apis.ITokenApi
import com.cendrite.infrastructure.clients.base.ApiClient
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Instant

class TokenClientTest {
    private val server = MockWebServer()
    private lateinit var client: TokenClient

    @Before
    fun start() {
        server.start()
        client = TokenClient(ApiClient(server.url("/api/identity/").toString(), ITokenApi::class.java, OkHttpClient()))
    }

    @After
    fun stop() = server.close()

    @Test
    fun `getNonce sends the user and device`() = runBlocking {
        server.enqueue(MockResponse(body = """{"nonceId":"nonce","deviceId":"device","nonceValue":"AAEC","other":1}"""))

        val nonce = (client.getNonce(GetNonceRequest("user", "device")) as Result.Success).value

        assertEquals("nonce", nonce.nonceId)
        assertEquals("AAEC", nonce.nonceValue)
        assertEquals("/api/identity/nonce?userId=user&deviceId=device", server.takeRequest().target)
    }

    @Test
    fun `verifyNonce sends the signature and reads the server's date`() = runBlocking {
        server.enqueue(MockResponse(body = """{"jwt":"jwt","expiresAt":"2026-12-22T14:00:00.1234567Z","tokenResponses":[]}"""))

        val result = client.verifyNonce(VerifyNonceRequest("user", "device", "nonce", "signature", true, emptyList()))

        val verified = (result as Result.Success).value
        assertEquals("jwt", verified.jwt)
        assertEquals(Instant.parse("2026-12-22T14:00:00.123456700Z"), verified.expiresAt)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/identity/verify-nonce", request.target)
        assertEquals(
            """{"userId":"user","deviceId":"device","nonceId":"nonce","nonce":"signature","announce":true,"tokenRequests":[]}""",
            request.body?.utf8(),
        )
    }

    @Test
    fun `problem details become an error`() = runBlocking {
        val body = """{"title":"Forbidden","status":403,"errors":[{"code":"device.revoked","type":7,"description":"Removed"}]}"""

        assertEquals(Error("device.revoked", ErrorType.Forbidden, "Removed"), getNonceError(MockResponse(403, body = body)))
        assertEquals("device.revoked", getNonceError(MockResponse(401, body = body)).code)
    }

    @Test
    fun `other failures become an error`() = runBlocking {
        assertEquals(Error.unauthorized(), getNonceError(MockResponse(401)))
        assertEquals(ErrorType.Failure, getNonceError(MockResponse(502, body = "<html>")).type)
        assertEquals(ErrorType.Failure, getNonceError(MockResponse(body = "<html>")).type)
    }

    @Test
    fun `an unreachable server becomes an error`() = runBlocking {
        server.close()

        assertEquals(
            Error.failure("Could not reach the server."),
            (client.getNonce(GetNonceRequest("user", "device")) as Result.Failure).error,
        )
    }

    private suspend fun getNonceError(response: MockResponse): Error {
        server.enqueue(response)
        return (client.getNonce(GetNonceRequest("user", "device")) as Result.Failure).error
    }
}
