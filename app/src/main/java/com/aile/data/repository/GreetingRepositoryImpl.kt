package com.aile.data.repository

import com.aile.data.datasource.GreetingLocalDataSource
import com.aile.data.mapper.GreetingMapper
import com.aile.domain.model.GreetingMessage
import com.aile.domain.repository.GreetingRepository

class GreetingRepositoryImpl(
    private val localDataSource: GreetingLocalDataSource,
    private val mapper: GreetingMapper
) : GreetingRepository {

    override suspend fun getGreeting(): GreetingMessage {
        val dataModel = localDataSource.fetchGreeting()
        return mapper.toDomain(dataModel)
    }
}
