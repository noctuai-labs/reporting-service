package com.noctuai.reportingservice.controller

import com.noctuai.reportingservice.configuration.properties.SseProperties
import com.noctuai.reportingservice.controller.api.AlarmingEventStreamingMessage
import com.noctuai.reportingservice.controller.api.CustomAlarmingEventsStreamingApi
import com.noctuai.reportingservice.mapper.alarmingevent.toModel
import com.noctuai.reportingservice.mapper.alarmingevent.toSSEResponseModel
import com.noctuai.reportingservice.mapper.toModel
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingFilterDetails
import com.noctuai.reportingservice.service.alarmingevent.streaming.AlarmingEventStreamingService
import generated.com.noctuai.reportingservice.model.AlarmingEventIgnoredIncludeStatus
import generated.com.noctuai.reportingservice.model.AlarmingEventResolvedIncludeStatus
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import org.springframework.http.codec.ServerSentEvent
import org.springframework.web.bind.annotation.RestController
import java.time.OffsetDateTime
import generated.com.noctuai.reportingservice.model.AnalyticsType as AnalyticsTypeInApi

@RestController
class AlarmingEventStreamingController(
    private val sseProperties: SseProperties,
    private val alarmingEventStreamingService: AlarmingEventStreamingService
) : CustomAlarmingEventsStreamingApi {
    private val logger = KotlinLogging.logger { }

    override fun getAlarmingEventsStream(
        streamIds: List<String>?,
        analyticsTypes: List<AnalyticsTypeInApi>?,
        tagIds: List<String>?,
        favouriteOnly: Boolean,
        ignoredStatus: AlarmingEventIgnoredIncludeStatus,
        resolvedStatus: AlarmingEventResolvedIncludeStatus,
        liveMode: Boolean,
        timeFrameFrom: OffsetDateTime?,
        timeFrameTo: OffsetDateTime?
    ): Flow<ServerSentEvent<out AlarmingEventStreamingMessage>> {
        val filterDetails = AlarmingFilterDetails.build(
            streamIds = streamIds?.toSet(),
            analyticsTypes = analyticsTypes?.map { it.toModel() }?.toSet(),
            tagIds = tagIds?.toSet(),
            favouriteOnly = favouriteOnly,
            ignoredInclusion = ignoredStatus.toModel(),
            resolvedInclusion = resolvedStatus.toModel(),
            liveMode = liveMode,
            timeFrameFrom = timeFrameFrom,
            timeFrameTo = timeFrameTo
        )
        logger.info { "Received request to retrieve alarming events stream with filterDetails: $filterDetails" }
        val alarmingFlow = alarmingEventStreamingService.getAlarmingEventsStream(filterDetails)
            .map { it.toSSEResponseModel() }

        return merge(alarmingFlow, sseLifecycleFlow())
    }

    private fun sseLifecycleFlow() =
        flow<ServerSentEvent<out AlarmingEventStreamingMessage>> {
            while (true) {
                delay(sseProperties.heartbeat.intervalMillis)
                emit(SseLifecycleEvents.HEARTBEAT)
            }
        }
            .onStart { emit(SseLifecycleEvents.START) }
            .onCompletion { emit(SseLifecycleEvents.COMPLETION) }
}
