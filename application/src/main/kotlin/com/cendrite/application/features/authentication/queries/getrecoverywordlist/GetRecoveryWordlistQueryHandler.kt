package com.cendrite.application.features.authentication.queries.getrecoverywordlist

import com.cendrite.application.abstractions.IQueryHandler
import com.cendrite.application.contracts.services.IAccountKey
import com.cendrite.domain.common.Result
import javax.inject.Inject

class GetRecoveryWordlistQueryHandler @Inject constructor(
    private val accountKey: IAccountKey,
) : IQueryHandler<GetRecoveryWordlistQuery, List<String>> {
    override suspend fun handle(query: GetRecoveryWordlistQuery): Result<List<String>> =
        Result.ok(accountKey.getRecoveryWordlist())
}
