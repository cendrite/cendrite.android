package com.cendrite.application.abstractions

import com.cendrite.domain.common.Result

interface ICommandHandler<in TCommand : ICommand<TResponse>, TResponse> {
    suspend fun handle(command: TCommand): Result<TResponse>
}
