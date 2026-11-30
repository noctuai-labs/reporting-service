package com.noctuai.reportingservice.model.renderer

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.OffsetDateTime

data class ReportFrameRequest(
    @JsonProperty("alarmID") val alarmId: String,
    @JsonProperty("streamID") val vpaStreamId: String,
    val timestamp: OffsetDateTime,
    val analyticsDetails: AnalyticsDetails
)

data class ReportVideoRequest(
    @JsonProperty("alarmID") val alarmId: String,
    @JsonProperty("streamID") val vpaStreamId: String,
    val timestamp: OffsetDateTime,
    val analyticsDetails: AnalyticsDetails,
    val symmetricPaddingTimeSeconds: Int
)
