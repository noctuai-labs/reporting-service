package com.noctuai.reportingservice.model.renderer

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.EXISTING_PROPERTY,
    property = "status"
)
@JsonSubTypes(
    JsonSubTypes.Type(ReportFrameResponse.Success::class, name = "SUCCESS"),
    JsonSubTypes.Type(ReportFrameResponse.Failure::class, name = "FAILURE"),
)
sealed interface ReportFrameResponse {
    @get:JsonProperty("alarmID")
    val alarmId: String
    val status: ReportStatus

    data class Success(
        override val alarmId: String,
        val originalSizeFramePath: String,
        val thumbnailFramePath: String
    ) : ReportFrameResponse {
        override val status = ReportStatus.SUCCESS
    }

    data class Failure(
        override val alarmId: String,
        val failureReason: String
    ) : ReportFrameResponse {
        override val status = ReportStatus.FAILURE
    }
}

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.EXISTING_PROPERTY,
    property = "status"
)
@JsonSubTypes(
    JsonSubTypes.Type(ReportVideoResponse.Success::class, name = "SUCCESS"),
    JsonSubTypes.Type(ReportVideoResponse.Failure::class, name = "FAILURE"),
)
sealed interface ReportVideoResponse {
    @get:JsonProperty("alarmID")
    val alarmId: String
    val status: ReportStatus

    data class Success(
        override val alarmId: String,
        val videoPath: String,
    ) : ReportVideoResponse {
        override val status = ReportStatus.SUCCESS
    }

    data class Failure(
        override val alarmId: String,
        val failureReason: String
    ) : ReportVideoResponse {
        override val status = ReportStatus.FAILURE
    }
}

enum class ReportStatus { SUCCESS, FAILURE }
