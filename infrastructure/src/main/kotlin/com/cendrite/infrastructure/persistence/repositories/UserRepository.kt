package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.application.contracts.repositories.IUserRepository
import com.cendrite.domain.aggregates.User
import com.cendrite.infrastructure.persistence.CendriteDatabase
import com.cendrite.infrastructure.persistence.mappers.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class UserRepository @Inject constructor(
    private val database: CendriteDatabase,
) : IUserRepository {
    override suspend fun create(user: User) = save(user)

    override suspend fun get(): User = withContext(Dispatchers.IO) {
        database.transactionWithResult {
            val user = database.userQueries.get().executeAsOneOrNull() ?: error("No user found")
            user.toDomain(database.userConnectionIdQueries.getByUserId(user.id).executeAsList())
        }
    }

    override suspend fun update(user: User) = save(user)

    override suspend fun delete() {
        withContext(Dispatchers.IO) { database.userQueries.deleteAll() }
    }

    private suspend fun save(user: User) = withContext(Dispatchers.IO) {
        database.transaction {
            database.userQueries.save(user.id, user.username, user.userTag, user.avatarKey, user.displayName)
            database.userConnectionIdQueries.deleteByUserId(user.id)
            user.connectionIds.forEach { database.userConnectionIdQueries.insert(it.connectionId, it.userId) }
        }
    }
}
