package com.noctuai.reportingservice.integrationtest.util

import com.noctuai.reportingservice.model.alarmingevent.AlarmingEventDTO
import com.noctuai.reportingservice.model.renderer.ReportFrameResponse
import com.noctuai.reportingservice.model.renderer.ReportVideoResponse
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class TestKafkaTemplate(
    private val kafkaTemplate: KafkaTemplate<String, Any>,
    @Value("\${application.kafka.topics.inbound.report-frame-response}") private val reportFrameResponseTopic: String,
    @Value("\${application.kafka.topics.inbound.report-video-response}") private val reportVideoResponseTopic: String,
    @Value("\${application.kafka.topics.inbound.alarming-event}") private val alarmingEventTopic: String,
) {
    private val logger = KotlinLogging.logger { }

    fun sendReportFrameResponse(response: ReportFrameResponse) {
        logger.info { "Sending mocked ${response.status} report frame response for alarmId: $response" }
        kafkaTemplate.send(reportFrameResponseTopic, response).get()
    }

    fun sendReportVideoResponse(response: ReportVideoResponse) {
        logger.info { "Sending mocked ${response.status} report video response for alarmId: $response" }
        kafkaTemplate.send(reportVideoResponseTopic, response).get()
    }

    fun sendAlarmingEvent(event: AlarmingEventDTO) {
        logger.info { "Sending mocked alarming event for streamId ${event.streamId} and timestamp ${event.telemetryTimestamp}" }
        kafkaTemplate.send(alarmingEventTopic, event).get()
    }
}
