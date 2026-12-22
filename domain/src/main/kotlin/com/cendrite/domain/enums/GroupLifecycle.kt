package com.cendrite.domain.enums

enum class GroupLifecycle(val value: Int) {
    Draft(0),
    Creating(1),
    Active(2),
    Pending(3),
    Left(4),
    ;

    companion object {
        fun fromValue(value: Int): GroupLifecycle = entries.first { it.value == value }
    }
}
