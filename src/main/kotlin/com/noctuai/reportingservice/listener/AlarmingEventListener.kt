package com.noctuai.reportingservice.listener

import com.noctuai.reportingservice.model.alarmingevent.AlarmingEventDTO
import com.noctuai.reportingservice.service.alarmingevent.AlarmingEventService
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class AlarmingEventListener(
    private val alarmingEventService: AlarmingEventService
) {
    private val logger = KotlinLogging.logger { }

    @KafkaListener(topics = ["\${application.kafka.topics.inbound.alarming-event}"])
    fun handleAlarmingEventMessage(message: AlarmingEventDTO) {
        logger.info { "Received kafka alarming message for streamId: ${message.streamId} and analyticsType: ${message.analyticsType}" }
        alarmingEventService.handleAlarmingEvent(message)
    }
}
