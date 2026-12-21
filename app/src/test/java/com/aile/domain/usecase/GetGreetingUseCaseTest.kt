package com.aile.domain.usecase

import com.aile.domain.common.AppResult
import com.aile.domain.model.GreetingMessage
import com.aile.domain.repository.GreetingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetGreetingUseCaseTest {

    @Test
    fun invoke_returnsTrimmedGreetingOnSuccess() = runBlocking {
        val repository = FakeGreetingRepository { GreetingMessage(target = "  Android  ") }
        val useCase = GetGreetingUseCase(repository)

        val result = useCase()

        assertEquals(AppResult.Success(GreetingMessage(target = "Android")), result)
    }

    @Test
    fun invoke_returnsErrorWhenTargetIsBlank() = runBlocking {
        val repository = FakeGreetingRepository { GreetingMessage(target = "   ") }
        val useCase = GetGreetingUseCase(repository)

        val result = useCase()

        assertTrue(result is AppResult.Error)
        assertTrue((result as AppResult.Error).exception is IllegalArgumentException)
    }

    @Test
    fun invoke_returnsErrorWhenRepositoryThrows() = runBlocking {
        val expected = IllegalStateException("data unavailable")
        val repository = FakeGreetingRepository { throw expected }
        val useCase = GetGreetingUseCase(repository)

        val result = useCase()

        assertEquals(AppResult.Error(expected), result)
    }

    @Test(expected = CancellationException::class)
    fun invoke_rethrowsCancellationException() = runBlocking {
        val repository = FakeGreetingRepository { throw CancellationException("cancelled") }
        val useCase = GetGreetingUseCase(repository)

        useCase()
        Unit
    }

    private class FakeGreetingRepository(
        private val provider: suspend () -> GreetingMessage
    ) : GreetingRepository {
        override suspend fun getGreeting(): GreetingMessage = provider()
    }
}
