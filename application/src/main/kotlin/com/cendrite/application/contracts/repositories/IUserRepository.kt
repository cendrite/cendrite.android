package com.cendrite.application.contracts.repositories

import com.cendrite.domain.aggregates.User

interface IUserRepository {
    suspend fun create(user: User)

    suspend fun get(): User

    suspend fun update(user: User)

    suspend fun delete()
}
