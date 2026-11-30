package com.noctuai.reportingservice.mapper.alarmingevent

import com.noctuai.reportingservice.entity.AlarmingEventEntity
import com.noctuai.reportingservice.mapper.toApiModel
import generated.com.noctuai.reportingservice.model.AlarmingEventResponse
import generated.com.noctuai.reportingservice.model.PatchAlarmingEventRequest

fun AlarmingEventEntity.updateWith(patchAlarmingEventRequest: PatchAlarmingEventRequest) = apply {
    patchAlarmingEventRequest.isIgnored?.let { isIgnored = it }
    patchAlarmingEventRequest.isFavourite?.let { isFavourite = it }
    patchAlarmingEventRequest.isResolved?.let { isResolved = it }
}

fun AlarmingEventEntity.toResponseModel() = AlarmingEventResponse(
    alarmId = id,
    streamId = streamId,
    timestamp = telemetryTimestamp,
    analyticsType = analyticsType.toApiModel(),
    eventType = eventType.toApiModel(),
    isFavourite = isFavourite,
    isResolved = isResolved,
    isIgnored = isIgnored,
    thumbnail = thumbnail.toApiModel(),
    image = image.toApiModel(),
    video = video.toApiModel()
)
