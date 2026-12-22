package com.cendrite.infrastructure.clients.base

internal object Urls {
    private const val CONDUIT = "https://conduit.xhykl49jkg.org/api/"

    const val AUTH = "${CONDUIT}identity/"
    const val KEYSTORE = "${CONDUIT}keys/"
    const val RELAY = "https://chatserver.xhykl49jkg.org/"
}
