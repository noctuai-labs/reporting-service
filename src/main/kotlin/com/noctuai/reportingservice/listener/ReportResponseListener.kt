package com.noctuai.reportingservice.listener

import com.noctuai.reportingservice.model.renderer.ReportFrameResponse
import com.noctuai.reportingservice.model.renderer.ReportVideoResponse
import com.noctuai.reportingservice.service.alarmingevent.AlarmingEventService
import com.noctuai.reportingservice.util.ExclusiveBlockingHandler
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

private typealias AlarmId = String

@Component
class ReportResponseListener(
    private val alarmingEventService: AlarmingEventService
) {
    private val logger = KotlinLogging.logger { }
    private val exclusiveAlarmTasksHandler = ExclusiveBlockingHandler<AlarmId>()

    @KafkaListener(topics = ["\${application.kafka.topics.inbound.report-frame-response}"])
    fun handleFrameResponseMessage(response: ReportFrameResponse) {
        exclusiveAlarmTasksHandler.runExclusiveTask(response.alarmId) {
            logReceivedResponse(response)
            alarmingEventService.handleReportFrameResponse(response)
        }
    }

    @KafkaListener(topics = ["\${application.kafka.topics.inbound.report-video-response}"])
    fun handleVideoResponseMessage(response: ReportVideoResponse) {
        exclusiveAlarmTasksHandler.runExclusiveTask(response.alarmId) {
            logReceivedResponse(response)
            alarmingEventService.handleReportVideoResponse(response)
        }
    }

    private fun logReceivedResponse(response: ReportVideoResponse) {
        when (response) {
            is ReportVideoResponse.Success ->
                logger.info { "Received success video report response for alarmID: ${response.alarmId}" }

            is ReportVideoResponse.Failure ->
                logger.warn {
                    "Received failure video report response for alarmID: ${response.alarmId}." +
                        " Failure reason: [${response.failureReason}]"
                }
        }
    }

    private fun logReceivedResponse(response: ReportFrameResponse) {
        when (response) {
            is ReportFrameResponse.Success ->
                logger.info { "Received success frame report response for alarmID: ${response.alarmId}" }

            is ReportFrameResponse.Failure ->
                logger.warn {
                    "Received failure frame report response for alarmID: ${response.alarmId}." +
                        " Failure reason: [${response.failureReason}]"
                }
        }
    }
}
