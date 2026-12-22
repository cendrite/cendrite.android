package com.cendrite.domain.enums

enum class LedgerEventStatus(val value: Int) {
    Applied(0),
    Rejected(1),
    Stalled(2),
    ;

    companion object {
        fun fromValue(value: Int): LedgerEventStatus = entries.first { it.value == value }
    }
}
