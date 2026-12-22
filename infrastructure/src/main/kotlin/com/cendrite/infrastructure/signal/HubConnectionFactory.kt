package com.cendrite.infrastructure.signal

import com.cendrite.domain.common.Result
import com.cendrite.infrastructure.services.TokenManager
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import kotlinx.coroutines.rx3.rxSingle

internal class HubConnectionFactory(
    private val baseUrl: String,
    private val tokenManager: TokenManager,
) {
    fun create(key: HubKey): HubConnection =
        HubConnectionBuilder.create(baseUrl + key.path)
            .withAccessTokenProvider(
                rxSingle {
                    when (val jwt = tokenManager.getValidJwt()) {
                        is Result.Success -> jwt.value
                        is Result.Failure -> throw HubTokenException(jwt.error)
                    }
                },
            )
            .build()
}
