package com.noctuai.reportingservice.controller.api

import com.fasterxml.jackson.annotation.JsonValue
import generated.com.noctuai.reportingservice.model.AlarmingEventIgnoredIncludeStatus
import generated.com.noctuai.reportingservice.model.AlarmingEventResolvedIncludeStatus
import generated.com.noctuai.reportingservice.model.AlarmingEventStreamingNewItemResponse
import generated.com.noctuai.reportingservice.model.AlarmingEventStreamingUpdateResponse
import generated.com.noctuai.reportingservice.model.AnalyticsType
import kotlinx.coroutines.flow.Flow
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.MediaType
import org.springframework.http.codec.ServerSentEvent
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import java.time.OffsetDateTime

@Validated
@RequestMapping("\${api.base-path:/alarming-reporting}")
interface CustomAlarmingEventsStreamingApi {

    @GetMapping(
        "/alarming-events/stream",
        produces = [MediaType.TEXT_EVENT_STREAM_VALUE]
    )
    fun getAlarmingEventsStream(
        @RequestParam streamIds: List<String>?,
        @RequestParam analyticsTypes: List<AnalyticsType>?,
        @RequestParam tagIds: List<String>?,
        @RequestParam favouriteOnly: Boolean = false,
        @RequestParam ignoredStatus: AlarmingEventIgnoredIncludeStatus = AlarmingEventIgnoredIncludeStatus.UNIGNORED,
        @RequestParam resolvedStatus: AlarmingEventResolvedIncludeStatus = AlarmingEventResolvedIncludeStatus.UNRESOLVED,
        @RequestParam liveMode: Boolean = true,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) timeFrameFrom: OffsetDateTime?,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) timeFrameTo: OffsetDateTime?
    ): Flow<ServerSentEvent<out AlarmingEventStreamingMessage>>
}

sealed interface AlarmingEventStreamingMessage {
    data class New(@JsonValue val value: AlarmingEventStreamingNewItemResponse) : AlarmingEventStreamingMessage
    data class Update(@JsonValue val value: AlarmingEventStreamingUpdateResponse) : AlarmingEventStreamingMessage

    sealed class State(val status: AlarmingEventStreamProcessingStatus) : AlarmingEventStreamingMessage {
        data object Started : State(AlarmingEventStreamProcessingStatus.STARTED)
        data object Completed : State(AlarmingEventStreamProcessingStatus.COMPLETED)
    }
}

enum class AlarmingEventStreamProcessingStatus { STARTED, COMPLETED }
