package com.noctuai.reportingservice.model.alarmingevent.streaming

import com.noctuai.reportingservice.entity.RenderedResource
import com.noctuai.reportingservice.model.common.AnalyticsType
import com.noctuai.reportingservice.model.common.EventType
import com.noctuai.reportingservice.model.common.StreamTag
import java.time.OffsetDateTime
import java.util.UUID

sealed interface AlarmingEventStreamingItem {
    data class New(
        val alarmId: UUID,
        val streamId: String,
        val streamName: String,
        val tags: List<StreamTag>,
        val eventType: EventType,
        val timestamp: OffsetDateTime,
        val analyticsType: AnalyticsType,
        val isFavourite: Boolean,
        val isResolved: Boolean,
        val isIgnored: Boolean,
        val thumbnail: RenderedResource,
        val image: RenderedResource,
        val video: RenderedResource
    ) : AlarmingEventStreamingItem

    data class Update(
        val alarmId: UUID,
        val thumbnail: RenderedResource? = null,
        val image: RenderedResource? = null,
        val video: RenderedResource? = null
    ) : AlarmingEventStreamingItem
}
