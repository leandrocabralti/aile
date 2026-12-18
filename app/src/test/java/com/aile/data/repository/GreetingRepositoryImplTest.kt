package com.aile.data.repository

import com.aile.data.datasource.GreetingLocalDataSource
import com.aile.data.datasource.InMemoryGreetingLocalDataSource
import com.aile.data.mapper.GreetingMapper
import com.aile.data.model.GreetingDataModel
import com.aile.domain.model.GreetingMessage
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingRepositoryImplTest {

    @Test
    fun getGreeting_fetchesFromLocalDataSourceAndMapsToDomain() = runBlocking {
        val dataSource = InMemoryGreetingLocalDataSource(defaultRecipient = "Aile")
        val repository = GreetingRepositoryImpl(
            localDataSource = dataSource,
            mapper = GreetingMapper()
        )

        val greeting = repository.getGreeting()

        assertEquals(GreetingMessage(target = "Aile"), greeting)
    }

    @Test
    fun inMemoryLocalDataSource_usesAndroidAsDefaultRecipient() = runBlocking {
        val dataSource = InMemoryGreetingLocalDataSource()

        val dataModel = dataSource.fetchGreeting()

        assertEquals(GreetingDataModel(recipient = "Android"), dataModel)
    }

    @Test(expected = IllegalStateException::class)
    fun getGreeting_propagatesDataSourceException() = runBlocking {
        val failingDataSource = object : GreetingLocalDataSource {
            override suspend fun fetchGreeting(): GreetingDataModel {
                throw IllegalStateException("storage error")
            }
        }
        val repository = GreetingRepositoryImpl(
            localDataSource = failingDataSource,
            mapper = GreetingMapper()
        )

        repository.getGreeting()
        Unit
    }
}
