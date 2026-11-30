package com.noctuai.reportingservice.model.alarmingevent

import com.noctuai.reportingservice.model.common.AnalyticsType
import com.noctuai.reportingservice.model.common.EventType
import java.math.BigDecimal
import java.time.OffsetDateTime

data class FlareInspectionEventDTO(
    override val streamId: String,
    override val vpaStreamId: String,
    override val telemetryTimestamp: OffsetDateTime,
    val zoneId: String,
    val detectionBox: BoundingBoxDTO?,
    val detectionConfidence: BigDecimal,
    val flareInspectionEventType: FlareInspectionEventType
) : AlarmingEventDTO {
    override val analyticsType = AnalyticsType.FlareInspection
    override val eventType = flareInspectionEventType.toPlainEventType()
}

enum class FlareInspectionEventType { FIRE_NOT_DETECTED, SMOKE_DETECTED }

private fun FlareInspectionEventType.toPlainEventType() = when (this) {
    FlareInspectionEventType.FIRE_NOT_DETECTED -> EventType.FLARE_FIRE
    FlareInspectionEventType.SMOKE_DETECTED -> EventType.FLARE_SMOKE
}
