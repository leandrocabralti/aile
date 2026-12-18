package com.aile.di

import com.aile.data.common.DefaultDispatcherProvider
import com.aile.data.datasource.GreetingLocalDataSource
import com.aile.data.datasource.InMemoryGreetingLocalDataSource
import com.aile.data.mapper.GreetingMapper
import com.aile.data.repository.GreetingRepositoryImpl
import com.aile.domain.common.DispatcherProvider
import com.aile.domain.common.NoParamsUseCase
import com.aile.domain.model.GreetingMessage
import com.aile.domain.repository.GreetingRepository
import com.aile.domain.usecase.GetGreetingUseCase
import com.aile.ui.home.HomeViewModelFactory

interface AppContainer {
    val dispatcherProvider: DispatcherProvider
    val greetingRepository: GreetingRepository
    val getGreetingUseCase: NoParamsUseCase<GreetingMessage>
    val homeViewModelFactory: HomeViewModelFactory
}

class DefaultAppContainer : AppContainer {

    override val dispatcherProvider: DispatcherProvider by lazy {
        DefaultDispatcherProvider()
    }

    private val greetingLocalDataSource: GreetingLocalDataSource by lazy {
        InMemoryGreetingLocalDataSource()
    }

    private val greetingMapper: GreetingMapper by lazy {
        GreetingMapper()
    }

    override val greetingRepository: GreetingRepository by lazy {
        GreetingRepositoryImpl(
            localDataSource = greetingLocalDataSource,
            mapper = greetingMapper
        )
    }

    override val getGreetingUseCase: NoParamsUseCase<GreetingMessage> by lazy {
        GetGreetingUseCase(greetingRepository = greetingRepository)
    }

    override val homeViewModelFactory: HomeViewModelFactory by lazy {
        HomeViewModelFactory(
            getGreetingUseCase = getGreetingUseCase,
            dispatcherProvider = dispatcherProvider
        )
    }
}
