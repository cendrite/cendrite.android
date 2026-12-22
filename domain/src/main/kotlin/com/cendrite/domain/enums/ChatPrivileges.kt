package com.cendrite.domain.enums

enum class ChatPrivileges(val value: Int) {
    None(0),
    Member(1),
    Admin(2),
    Owner(3),
    ;

    companion object {
        fun fromValue(value: Int): ChatPrivileges = entries.first { it.value == value }
    }
}
