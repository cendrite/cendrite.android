package com.cendrite.infrastructure.services

import com.cendrite.application.contracts.services.ITokenManager
import com.cendrite.domain.common.Error
import com.cendrite.domain.common.ErrorType
import com.cendrite.domain.common.Result
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class TokenManagerTest {
    private val tokenProvider = FakeTokenProvider()
    private val tokenManager = TokenManager(tokenProvider, FakeNonceSigner())

    @Test
    fun `init signs the nonce and announces the device`() = runTest {
        assertTrue(tokenManager.init("user", "device") is Result.Success)

        val request = tokenProvider.verifyRequests.single()
        assertEquals("user", request.userId)
        assertEquals("device", request.deviceId)
        assertEquals("nonce", request.nonceId)
        assertEquals("signed-value", request.nonce)
        assertTrue(request.announce)
        assertEquals("jwt-1", tokenManager.getJwt())
    }

    @Test
    fun `refreshes at the same time only sign in once`() = runTest {
        tokenManager.init("user", "device")

        List(5) { async { tokenManager.refreshTokens() } }.awaitAll()

        assertEquals("jwt-2", tokenManager.getJwt())
        assertEquals(listOf(true, false), tokenProvider.verifyRequests.map { it.announce })
    }

    @Test
    fun `getValidJwt only refreshes a token about to expire`() = runTest {
        tokenManager.init("user", "device")
        assertEquals(Result.ok("jwt-1"), tokenManager.getValidJwt())

        tokenProvider.expiresAt = Instant.now().plusSeconds(30)
        tokenManager.refreshTokens()

        assertEquals(Result.ok("jwt-3"), tokenManager.getValidJwt())
    }

    @Test
    fun `a revoked device keeps its error code`() = runTest {
        tokenProvider.nonceError = Error(ITokenManager.DEVICE_REVOKED_CODE, ErrorType.Forbidden)

        val result = tokenManager.init("user", "device")

        assertEquals(ITokenManager.DEVICE_REVOKED_CODE, (result as Result.Failure).error.code)
        assertNull(tokenManager.getJwt())
    }

    @Test
    fun `a refresh that finishes after sign out keeps no token`() = runTest {
        tokenManager.init("user", "device")
        tokenProvider.beforeVerify = { tokenManager.disableAndClear() }

        assertTrue(tokenManager.refreshTokens() is Result.Failure)

        assertNull(tokenManager.getJwt())
        assertTrue(tokenManager.getValidJwt() is Result.Failure)
    }
}
