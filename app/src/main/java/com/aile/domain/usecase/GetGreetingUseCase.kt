package com.aile.domain.usecase

import com.aile.domain.common.AppResult
import com.aile.domain.common.NoParamsUseCase
import com.aile.domain.common.runResultCatching
import com.aile.domain.model.GreetingMessage
import com.aile.domain.repository.GreetingRepository

class GetGreetingUseCase(
    private val greetingRepository: GreetingRepository
) : NoParamsUseCase<GreetingMessage> {

    override suspend operator fun invoke(): AppResult<GreetingMessage> = runResultCatching {
        val greeting = greetingRepository.getGreeting()
        val normalizedTarget = greeting.target.trim()
        require(normalizedTarget.isNotEmpty()) {
            "Greeting target must not be blank"
        }
        GreetingMessage(target = normalizedTarget)
    }
}
