package com.cendrite.domain.enums

enum class MembershipWarning(val value: Int) {
    Tampered(2),
    ;

    companion object {
        fun fromValue(value: Int): MembershipWarning = entries.first { it.value == value }
    }
}
