package com.noctuai.reportingservice.mapper.alarmingevent

import com.noctuai.reportingservice.entity.AlarmingEventEntity
import com.noctuai.reportingservice.model.alarmingevent.AlarmingEventDTO

fun AlarmingEventDTO.toEntity() = AlarmingEventEntity(
    streamId = streamId,
    telemetryTimestamp = telemetryTimestamp,
    analyticsType = analyticsType,
    eventType = eventType,
    eventData = this
)
