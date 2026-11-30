package com.noctuai.reportingservice.service.alarmingevent

import com.noctuai.reportingservice.exception.ResourceNotFoundException
import com.noctuai.reportingservice.mapper.alarmingevent.toEntity
import com.noctuai.reportingservice.mapper.alarmingevent.updateWith
import com.noctuai.reportingservice.model.alarmingevent.AlarmingEventDTO
import com.noctuai.reportingservice.model.renderer.ReportFrameResponse
import com.noctuai.reportingservice.model.renderer.ReportVideoResponse
import com.noctuai.reportingservice.repository.AlarmingEventRepository
import com.noctuai.reportingservice.service.RendererRequestsService
import com.noctuai.reportingservice.util.saveIn
import com.noctuai.reportingservice.util.toUUID
import generated.com.noctuai.reportingservice.model.PatchAlarmingEventRequest
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AlarmingEventService(
    private val rendererRequestsService: RendererRequestsService,
    private val alarmingEventEntityRepository: AlarmingEventRepository,
    private val alarmingEventNotificationHandler: AlarmingEventNotificationHandler
) {
    private val logger = KotlinLogging.logger { }

    fun updateAlarmingEvent(alarmId: UUID, patchRequest: PatchAlarmingEventRequest) =
        findAlarmingEntityOrThrow(alarmId)
            .updateWith(patchRequest)
            .saveIn(alarmingEventEntityRepository)
            .also { logger.info { "Saved alarming entity with ID $alarmId after patch update" } }

    fun handleAlarmingEvent(alarmingEvent: AlarmingEventDTO) {
        val alarmingEventEntity = alarmingEvent.toEntity().saveIn(alarmingEventEntityRepository)
        logAboutSavedEvent(alarmingEvent, givenId = alarmingEventEntity.id)
        alarmingEventNotificationHandler.handleNewAlarmingEvent(alarmingEventEntity)
        rendererRequestsService.requestDataForEvent(alarmingEvent, alarmId = alarmingEventEntity.id.toString())
    }

    fun handleReportFrameResponse(response: ReportFrameResponse) {
        findAlarmingEntityOrThrow(response.alarmId.toUUID())
            .updateWith(response)
            .saveIn(alarmingEventEntityRepository)
            .also { logger.info { "Saved alarming entity with ID ${response.alarmId} with frame information" } }
            .also(alarmingEventNotificationHandler::handleResourceUpdateOfAlarmingEvent)
    }

    fun handleReportVideoResponse(response: ReportVideoResponse) {
        findAlarmingEntityOrThrow(response.alarmId.toUUID())
            .updateWith(response)
            .saveIn(alarmingEventEntityRepository)
            .also { logger.info { "Saved alarming entity with ID ${response.alarmId} with video information" } }
            .also(alarmingEventNotificationHandler::handleResourceUpdateOfAlarmingEvent)
    }

    private fun findAlarmingEntityOrThrow(alarmId: UUID) =
        alarmingEventEntityRepository.findByIdOrNull(alarmId)
            ?: throw ResourceNotFoundException("AlarmingEventEntity not found under ID $alarmId")

    private fun logAboutSavedEvent(
        alarmingEvent: AlarmingEventDTO,
        givenId: UUID
    ) {
        logger.info {
            "Saved alarming Event for " +
                "streamID: [${alarmingEvent.streamId}], " +
                "analyticsType: [${alarmingEvent.analyticsType}] " +
                "and telemetry timestamp: [${alarmingEvent.telemetryTimestamp}] " +
                "under given ID: [$givenId]"
        }
    }
}
