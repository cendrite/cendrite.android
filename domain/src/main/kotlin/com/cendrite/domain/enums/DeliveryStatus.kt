package com.cendrite.domain.enums

enum class DeliveryStatus(val value: Int) {
    Pending(0),
    Sent(1),
    Delivered(2),
    Failed(3),
    Read(4),
    Received(5),
    ;

    companion object {
        fun fromValue(value: Int): DeliveryStatus = entries.first { it.value == value }
    }
}
