package com.noctuai.reportingservice.model.alarmingevent

import com.noctuai.reportingservice.model.common.AnalyticsType
import com.noctuai.reportingservice.model.common.EventType
import java.math.BigDecimal
import java.time.OffsetDateTime

data class PPEMissingItemEventDTO(
    override val streamId: String,
    override val vpaStreamId: String,
    override val telemetryTimestamp: OffsetDateTime,
    val missingItemType: PPETrackedItem,
    val personId: String,
    val detectionBox: BoundingBoxDTO,
    val personDetectionConfidence: BigDecimal,
    val itemDetectionConfidence: BigDecimal
) : AlarmingEventDTO {
    override val analyticsType = AnalyticsType.PPE
    override val eventType = when (missingItemType) {
        PPETrackedItem.VEST -> EventType.MISSING_VEST
        PPETrackedItem.HARD_HAT -> EventType.MISSING_HARD_HAT
    }
}

enum class PPETrackedItem {
    VEST,
    HARD_HAT
}
