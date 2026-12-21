package com.aile.domain.common

import kotlinx.coroutines.flow.Flow

interface UseCase<in Params, out Result> {
    suspend operator fun invoke(params: Params): AppResult<Result>
}

interface NoParamsUseCase<out Result> {
    suspend operator fun invoke(): AppResult<Result>
}

interface FlowUseCase<in Params, out Result> {
    operator fun invoke(params: Params): Flow<AppResult<Result>>
}
