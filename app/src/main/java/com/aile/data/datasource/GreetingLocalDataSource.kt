package com.aile.data.datasource

import com.aile.data.model.GreetingDataModel

interface GreetingLocalDataSource {
    suspend fun fetchGreeting(): GreetingDataModel
}

class InMemoryGreetingLocalDataSource(
    private val defaultRecipient: String = DEFAULT_RECIPIENT
) : GreetingLocalDataSource {

    override suspend fun fetchGreeting(): GreetingDataModel =
        GreetingDataModel(recipient = defaultRecipient)

    private companion object {
        const val DEFAULT_RECIPIENT = "Android"
    }
}
