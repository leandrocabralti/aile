package com.aile.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.aile.domain.common.DispatcherProvider
import com.aile.domain.common.NoParamsUseCase
import com.aile.domain.model.GreetingMessage

class HomeViewModelFactory(
    private val getGreetingUseCase: NoParamsUseCase<GreetingMessage>,
    private val dispatcherProvider: DispatcherProvider
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(
                getGreetingUseCase = getGreetingUseCase,
                dispatcherProvider = dispatcherProvider
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
