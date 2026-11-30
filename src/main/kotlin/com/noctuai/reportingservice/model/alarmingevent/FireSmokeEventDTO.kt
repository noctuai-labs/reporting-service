package com.noctuai.reportingservice.model.alarmingevent

import com.noctuai.reportingservice.model.common.AnalyticsType
import com.noctuai.reportingservice.model.common.EventType
import java.math.BigDecimal
import java.time.OffsetDateTime

data class FireSmokeEventDTO(
    override val streamId: String,
    override val vpaStreamId: String,
    override val telemetryTimestamp: OffsetDateTime,
    override val analyticsType: AnalyticsType,
    val fireSmokeEventType: FireSmokeEventType,
    val detectionConfidence: BigDecimal
) : AlarmingEventDTO {
    override val eventType = fireSmokeEventType.toPlainEventType()
}

enum class FireSmokeEventType { FIRE, SMOKE, FIRE_TUNNEL, SMOKE_TUNNEL }

private fun FireSmokeEventType.toPlainEventType() = when (this) {
    FireSmokeEventType.FIRE -> EventType.FIRE
    FireSmokeEventType.SMOKE -> EventType.SMOKE
    FireSmokeEventType.FIRE_TUNNEL -> EventType.FIRE_TUNNEL
    FireSmokeEventType.SMOKE_TUNNEL -> EventType.SMOKE_TUNNEL
}
