package com.noctuai.reportingservice.entity.converter

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.noctuai.reportingservice.model.alarmingevent.AlarmingEventDTO
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

@Converter(autoApply = true)
class AlarmingEventDTOConverter : AttributeConverter<AlarmingEventDTO, String> {
    private val objectMapper = jacksonObjectMapper().apply {
        registerModules(JavaTimeModule())
        enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
        disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
    }

    override fun convertToDatabaseColumn(attribute: AlarmingEventDTO): String =
        objectMapper.writeValueAsString(attribute)

    override fun convertToEntityAttribute(dbData: String): AlarmingEventDTO =
        objectMapper.readValue(dbData)
}
