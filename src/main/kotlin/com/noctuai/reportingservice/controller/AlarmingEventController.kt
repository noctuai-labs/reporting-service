package com.noctuai.reportingservice.controller

import com.noctuai.reportingservice.mapper.alarmingevent.toResponseModel
import com.noctuai.reportingservice.service.alarmingevent.AlarmingEventService
import com.noctuai.reportingservice.util.RestScope
import generated.com.noctuai.reportingservice.api.AlarmingEventsApi
import generated.com.noctuai.reportingservice.model.AlarmingEventResponse
import generated.com.noctuai.reportingservice.model.PatchAlarmingEventRequest
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class AlarmingEventController(
    private val alarmingEventService: AlarmingEventService
) : AlarmingEventsApi, RestScope {
    private val logger = KotlinLogging.logger { }

    override fun updateAlarmingEvent(
        alarmingEventId: UUID,
        patchAlarmingEventRequest: PatchAlarmingEventRequest
    ): ResponseEntity<AlarmingEventResponse> {
        logger.info { "Received request to update alarming event with ID [$alarmingEventId] with details: $patchAlarmingEventRequest" }
        return alarmingEventService.updateAlarmingEvent(alarmingEventId, patchAlarmingEventRequest)
            .toResponseModel()
            .toResponseEntity()
    }
}
