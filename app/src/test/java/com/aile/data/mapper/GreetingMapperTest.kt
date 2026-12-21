package com.aile.data.mapper

import com.aile.data.model.GreetingDataModel
import com.aile.domain.model.GreetingMessage
import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingMapperTest {

    @Test
    fun toDomain_mapsRecipientToTarget() {
        val mapper = GreetingMapper()
        val dataModel = GreetingDataModel(recipient = "Aile")

        val domainModel = mapper.toDomain(dataModel)

        assertEquals(GreetingMessage(target = "Aile"), domainModel)
    }
}
