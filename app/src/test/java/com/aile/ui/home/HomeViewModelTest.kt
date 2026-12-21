package com.aile.ui.home

import androidx.lifecycle.ViewModel
import com.aile.domain.common.AppResult
import com.aile.domain.common.DispatcherProvider
import com.aile.domain.common.NoParamsUseCase
import com.aile.domain.model.GreetingMessage
import com.aile.ui.common.UiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeViewModelTest {

    @Test
    fun init_loadsGreetingAndEmitsSuccessState() {
        val scope = createTestScope()
        try {
            val viewModel = HomeViewModel(
                getGreetingUseCase = FakeGetGreetingUseCase {
                    AppResult.Success(GreetingMessage(target = "Android"))
                },
                dispatcherProvider = TestDispatcherProvider(),
                externalScope = scope
            )

            assertEquals(
                UiState.Success(HomeContent(greetingTarget = "Android")),
                viewModel.uiState.value
            )
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun init_emitsErrorStateWhenUseCaseFails() {
        val scope = createTestScope()
        try {
            val viewModel = HomeViewModel(
                getGreetingUseCase = FakeGetGreetingUseCase {
                    AppResult.Error(IllegalStateException("load failed"))
                },
                dispatcherProvider = TestDispatcherProvider(),
                externalScope = scope
            )

            assertEquals(
                UiState.Error(message = "load failed"),
                viewModel.uiState.value
            )
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun loadGreeting_recoversFromErrorOnRetry() {
        val scope = createTestScope()
        try {
            var attempts = 0
            val viewModel = HomeViewModel(
                getGreetingUseCase = FakeGetGreetingUseCase {
                    attempts++
                    if (attempts == 1) {
                        AppResult.Error(IllegalStateException("temporary error"))
                    } else {
                        AppResult.Success(GreetingMessage(target = "Aile"))
                    }
                },
                dispatcherProvider = TestDispatcherProvider(),
                externalScope = scope
            )

            assertEquals(UiState.Error(message = "temporary error"), viewModel.uiState.value)

            viewModel.loadGreeting()

            assertEquals(
                UiState.Success(HomeContent(greetingTarget = "Aile")),
                viewModel.uiState.value
            )
        } finally {
            scope.cancel()
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun factory_throwsForUnknownViewModelClass() {
        val factory = HomeViewModelFactory(
            getGreetingUseCase = FakeGetGreetingUseCase {
                AppResult.Success(GreetingMessage(target = "Android"))
            },
            dispatcherProvider = TestDispatcherProvider()
        )

        factory.create(UnknownViewModel::class.java)
    }

    private fun createTestScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    private class FakeGetGreetingUseCase(
        private val block: suspend () -> AppResult<GreetingMessage>
    ) : NoParamsUseCase<GreetingMessage> {
        override suspend fun invoke(): AppResult<GreetingMessage> = block()
    }

    private class TestDispatcherProvider : DispatcherProvider {
        override val main: CoroutineDispatcher = Dispatchers.Unconfined
        override val io: CoroutineDispatcher = Dispatchers.Unconfined
        override val default: CoroutineDispatcher = Dispatchers.Unconfined
    }

    private class UnknownViewModel : ViewModel()
}
