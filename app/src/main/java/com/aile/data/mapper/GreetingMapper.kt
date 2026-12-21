package com.aile.data.mapper

import com.aile.data.model.GreetingDataModel
import com.aile.domain.model.GreetingMessage

class GreetingMapper {
    fun toDomain(dataModel: GreetingDataModel): GreetingMessage =
        GreetingMessage(target = dataModel.recipient)
}
