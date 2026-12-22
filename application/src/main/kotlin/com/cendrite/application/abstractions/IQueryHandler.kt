package com.cendrite.application.abstractions

import com.cendrite.domain.common.Result

interface IQueryHandler<in TQuery : IQuery<TResponse>, TResponse> {
    suspend fun handle(query: TQuery): Result<TResponse>
}
