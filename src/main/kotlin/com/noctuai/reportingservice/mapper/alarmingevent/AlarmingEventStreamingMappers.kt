package com.noctuai.reportingservice.mapper.alarmingevent

import com.noctuai.reportingservice.controller.api.AlarmingEventStreamingMessage
import com.noctuai.reportingservice.entity.AlarmingEventEntity
import com.noctuai.reportingservice.mapper.toApiModel
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingEventIgnoredInclusion
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingEventResolvedInclusion
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingEventStreamingItem
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingFilterDetails
import com.noctuai.reportingservice.model.common.SimpleStreamData
import com.noctuai.reportingservice.repository.AlarmingEventDBFilter
import com.noctuai.reportingservice.util.flatGroupBy
import generated.com.noctuai.reportingservice.model.AlarmingEventIgnoredIncludeStatus
import generated.com.noctuai.reportingservice.model.AlarmingEventResolvedIncludeStatus
import generated.com.noctuai.reportingservice.model.AlarmingEventStreamingNewItemResponse
import generated.com.noctuai.reportingservice.model.AlarmingEventStreamingUpdateResponse
import generated.com.noctuai.reportingservice.model.StreamingMessageType
import org.springframework.http.codec.ServerSentEvent

fun AlarmingEventStreamingItem.toSSEResponseModel(): ServerSentEvent<out AlarmingEventStreamingMessage> = when (this) {
    is AlarmingEventStreamingItem.New -> ServerSentEvent.builder(
        AlarmingEventStreamingMessage.New(
            AlarmingEventStreamingNewItemResponse(
                alarmId = alarmId,
                streamId = streamId,
                streamName = streamName,
                tags = tags.map { it.toApiModel() },
                eventType = eventType.toApiModel(),
                timestamp = timestamp,
                analyticsType = analyticsType.toApiModel(),
                isFavourite = isFavourite,
                isResolved = isResolved,
                isIgnored = isIgnored,
                thumbnail = thumbnail.toApiModel(),
                image = image.toApiModel(),
                video = video.toApiModel()
            )
        )
    ).event(StreamingMessageType.NEW.value).build()

    is AlarmingEventStreamingItem.Update -> ServerSentEvent.builder(
        AlarmingEventStreamingMessage.Update(
            AlarmingEventStreamingUpdateResponse(
                alarmId = alarmId,
                thumbnail = thumbnail?.toApiModel(),
                image = image?.toApiModel(),
                video = video?.toApiModel()
            )
        )
    ).event(StreamingMessageType.UPDATE.value).build()
}

fun AlarmingEventEntity.toNewStreamingItem(simpleStreamData: SimpleStreamData) =
    AlarmingEventStreamingItem.New(
        alarmId = id,
        streamId = streamId,
        streamName = simpleStreamData.name,
        tags = simpleStreamData.tags,
        eventType = eventType,
        timestamp = telemetryTimestamp,
        analyticsType = analyticsType,
        isFavourite = isFavourite,
        isResolved = isResolved,
        isIgnored = isIgnored,
        thumbnail = thumbnail,
        image = image,
        video = video
    )

fun AlarmingEventEntity.toUpdatedStreamingItem() = AlarmingEventStreamingItem.Update(
    alarmId = id,
    thumbnail = thumbnail,
    image = image,
    video = video
)

fun AlarmingFilterDetails.PastTime.toDBFilter(effectiveStreamIds: Set<String>?) =
    AlarmingEventDBFilter(
        streamIds = effectiveStreamIds,
        analyticsTypes = analyticsTypes,
        favouriteOnly = favouriteOnly,
        ignoredInclusion = ignoredInclusion,
        resolvedInclusion = resolvedInclusion,
        timeFrameFrom = timeFrameFrom,
        timeFrameTo = timeFrameTo
    )

fun AlarmingEventIgnoredIncludeStatus.toModel() = when (this) {
    AlarmingEventIgnoredIncludeStatus.IGNORED -> AlarmingEventIgnoredInclusion.IGNORED
    AlarmingEventIgnoredIncludeStatus.UNIGNORED -> AlarmingEventIgnoredInclusion.UNIGNORED
    AlarmingEventIgnoredIncludeStatus.ALL -> AlarmingEventIgnoredInclusion.ALL
}

fun AlarmingEventResolvedIncludeStatus.toModel() = when (this) {
    AlarmingEventResolvedIncludeStatus.RESOLVED -> AlarmingEventResolvedInclusion.RESOLVED
    AlarmingEventResolvedIncludeStatus.UNRESOLVED -> AlarmingEventResolvedInclusion.UNRESOLVED
    AlarmingEventResolvedIncludeStatus.ALL -> AlarmingEventResolvedInclusion.ALL
}

fun AlarmingFilterDetails.getEffectiveStreamIds(allStreams: Iterable<SimpleStreamData>): Set<String>? {
    val notNullableTagIds = tagIds ?: return streamIds
    val streamIdsByTagIds = allStreams.flatGroupBy(
        keySelector = { it.tags.asSequence().map { tag -> tag.tagId } },
        valueTransform = { it.id }
    )
    val streamIdsForFilteredTags = notNullableTagIds.flatMap { streamIdsByTagIds[it].orEmpty() }.toSet()
    return streamIds?.intersect(streamIdsForFilteredTags) ?: streamIdsForFilteredTags
}
