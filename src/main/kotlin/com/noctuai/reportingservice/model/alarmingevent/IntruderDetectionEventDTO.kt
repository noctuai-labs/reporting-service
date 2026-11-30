package com.noctuai.reportingservice.model.alarmingevent

import com.noctuai.reportingservice.model.common.AnalyticsType
import com.noctuai.reportingservice.model.common.EventType
import java.math.BigDecimal
import java.time.OffsetDateTime

data class IntruderDetectionEventDTO(
    override val streamId: String,
    override val vpaStreamId: String,
    override val telemetryTimestamp: OffsetDateTime,
    val detectionConfidence: BigDecimal,
    val detectionThreshold: BigDecimal
) : AlarmingEventDTO {
    override val eventType = EventType.INTRUDER_DETECTION
    override val analyticsType = AnalyticsType.IntruderDetection
}
