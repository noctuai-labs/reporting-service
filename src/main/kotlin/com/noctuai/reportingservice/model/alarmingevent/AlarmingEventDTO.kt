package com.noctuai.reportingservice.model.alarmingevent

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.noctuai.reportingservice.model.common.AnalyticsType
import com.noctuai.reportingservice.model.common.EventType
import java.time.OffsetDateTime

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.EXISTING_PROPERTY,
    visible = true,
    property = "analyticsType"
)
@JsonSubTypes(
    JsonSubTypes.Type(FallDetectionEventDTO::class, name = "FallDetection"),
    JsonSubTypes.Type(FireSmokeEventDTO::class, names = ["FireSmoke", "FireSmokeTunnel"]),
    JsonSubTypes.Type(PPEMissingItemEventDTO::class, name = "PPE"),
    JsonSubTypes.Type(FlareInspectionEventDTO::class, name = "FlareInspection"),
    JsonSubTypes.Type(IntruderDetectionEventDTO::class, name = "IntruderDetection"),
)
sealed interface AlarmingEventDTO {
    val streamId: String
    val vpaStreamId: String
    val telemetryTimestamp: OffsetDateTime
    val eventType: EventType
    val analyticsType: AnalyticsType
}
