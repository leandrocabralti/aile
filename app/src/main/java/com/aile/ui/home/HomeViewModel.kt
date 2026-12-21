package com.aile.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aile.domain.common.DispatcherProvider
import com.aile.domain.common.NoParamsUseCase
import com.aile.domain.common.fold
import com.aile.domain.model.GreetingMessage
import com.aile.ui.common.UiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(
    private val getGreetingUseCase: NoParamsUseCase<GreetingMessage>,
    private val dispatcherProvider: DispatcherProvider,
    private val externalScope: CoroutineScope? = null
) : ViewModel() {

    private val scope: CoroutineScope
        get() = externalScope ?: viewModelScope

    private val _uiState = MutableStateFlow<HomeUiState>(UiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadGreeting()
    }

    fun loadGreeting() {
        loadJob?.cancel()
        _uiState.value = UiState.Loading
        loadJob = scope.launch(dispatcherProvider.main) {
            val result = withContext(dispatcherProvider.io) {
                getGreetingUseCase()
            }
            _uiState.value = result.fold(
                onSuccess = { greeting ->
                    UiState.Success(HomeContent(greetingTarget = greeting.target))
                },
                onError = { throwable ->
                    UiState.Error(message = throwable.message)
                }
            )
        }
    }
}
