package com.cendrite.infrastructure.signal

internal enum class HubKey(val path: String) {
    ChangeEvents("change-eventhub"),
    Messaging("message-hub"),
}
