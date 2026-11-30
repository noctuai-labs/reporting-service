package com.noctuai.reportingservice.model.alarmingevent

import com.noctuai.reportingservice.model.common.AnalyticsType
import com.noctuai.reportingservice.model.common.EventType
import java.math.BigDecimal
import java.time.OffsetDateTime

data class FallDetectionEventDTO(
    override val streamId: String,
    override val vpaStreamId: String,
    val fallThreshold: BigDecimal,
    val isFallDetected: Boolean,
    val fallConfidence: BigDecimal,
    val numberOfPeopleOnFrame: Int,
    override val telemetryTimestamp: OffsetDateTime
) : AlarmingEventDTO {
    override val eventType = EventType.FALLEN
    override val analyticsType = AnalyticsType.FallDetection
}
