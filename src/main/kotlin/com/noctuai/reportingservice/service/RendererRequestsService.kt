package com.noctuai.reportingservice.service

import com.noctuai.reportingservice.configuration.properties.KafkaOutboundTopics
import com.noctuai.reportingservice.mapper.alarmingevent.toReportFrameRequest
import com.noctuai.reportingservice.mapper.alarmingevent.toReportVideRequest
import com.noctuai.reportingservice.model.alarmingevent.AlarmingEventDTO
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service
import java.util.concurrent.CompletableFuture

@Service
class RendererRequestsService(
    private val kafkaTemplate: KafkaTemplate<String, Any>,
    private val kafkaOutboundTopics: KafkaOutboundTopics,
    private val globalReportingSettingsService: GlobalReportingSettingsService,
) {
    private val logger = KotlinLogging.logger { }

    fun requestDataForEvent(event: AlarmingEventDTO, alarmId: String) {
        val frameRequest = event.toReportFrameRequest(alarmId)
        val videoRequest = event.toReportVideRequest(
            alarmId = alarmId,
            videoPaddingSeconds = globalReportingSettingsService.getSettings().videoCapturePaddingTimeSeconds
        )
        kafkaTemplate.send(kafkaOutboundTopics.reportFrameRequest, frameRequest)
            .withAlarmLoggingCallback(alarmId, "frame")
        kafkaTemplate.send(kafkaOutboundTopics.reportVideoRequest, videoRequest)
            .withAlarmLoggingCallback(alarmId, "video")
    }

    private fun CompletableFuture<*>.withAlarmLoggingCallback(alarmId: String, requestType: String) =
        whenComplete { _, throwable ->
            when (throwable) {
                null -> logger.info { "Successfully dispatched report $requestType request for alarmID: $alarmId" }
                else -> logger.error(throwable) { "Error while dispatching $requestType frame request for alarmID: $alarmId" }
            }
        }
}
