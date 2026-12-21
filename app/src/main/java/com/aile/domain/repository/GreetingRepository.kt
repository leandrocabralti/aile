package com.aile.domain.repository

import com.aile.domain.model.GreetingMessage

interface GreetingRepository {
    suspend fun getGreeting(): GreetingMessage
}
