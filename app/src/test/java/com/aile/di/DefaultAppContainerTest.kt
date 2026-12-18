package com.aile.di

import com.aile.domain.common.AppResult
import com.aile.domain.model.GreetingMessage
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class DefaultAppContainerTest {

    @Test
    fun container_wiresCleanArchitectureDependenciesEndToEnd() = runBlocking {
        val container: AppContainer = DefaultAppContainer()

        val result = container.getGreetingUseCase()

        assertEquals(AppResult.Success(GreetingMessage(target = "Android")), result)
        assertNotNull(container.dispatcherProvider)
        assertNotNull(container.homeViewModelFactory)
    }
}
