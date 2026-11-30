@file:Suppress("JpaAttributeTypeInspection") // https://youtrack.jetbrains.com/issue/IDEA-135655

package com.noctuai.reportingservice.entity

import com.noctuai.reportingservice.model.alarmingevent.AlarmingEventDTO
import com.noctuai.reportingservice.model.common.AnalyticsType
import com.noctuai.reportingservice.model.common.EventType
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Table
import java.time.OffsetDateTime

private const val TABLE_NAME = "alarming_events"

@Entity
@Table(name = TABLE_NAME)
class AlarmingEventEntity(
    val streamId: String,
    val telemetryTimestamp: OffsetDateTime,
    @Enumerated(EnumType.STRING) val analyticsType: AnalyticsType,
    @Enumerated(EnumType.STRING) val eventType: EventType,
    val eventData: AlarmingEventDTO
) : BaseEntity() {
    var thumbnail: RenderedResource = RenderedResource.NotYetAvailable
    var image: RenderedResource = RenderedResource.NotYetAvailable
    var video: RenderedResource = RenderedResource.NotYetAvailable

    var isFavourite = false
    var isResolved = false
    var isIgnored = false

    override fun toString(): String = "AlarmingEventEntity(" +
        "id=$id, " +
        "streamId=$streamId, " +
        "telemetryTimestamp=$telemetryTimestamp, " +
        "analyticsType=$analyticsType, " +
        "eventType=$eventType, " +
        "thumbnail=$thumbnail, " +
        "image=$image, " +
        "video=$video, " +
        "isFavourite=$isFavourite, " +
        "isResolved=$isResolved, " +
        "isIgnored=$isIgnored, " +
        "version=$version, " +
        "createdAt=$createdAt, " +
        "updatedAt=$updatedAt" +
        ")"
}

sealed interface RenderedResource {
    data object NotYetAvailable : RenderedResource
    data class NotAvailable(val reason: String) : RenderedResource
    data class Available(val resourcePath: String) : RenderedResource
}
