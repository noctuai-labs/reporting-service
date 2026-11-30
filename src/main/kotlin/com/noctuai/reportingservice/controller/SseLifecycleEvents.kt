package com.noctuai.reportingservice.controller

import com.noctuai.reportingservice.controller.api.AlarmingEventStreamingMessage
import generated.com.noctuai.reportingservice.model.StreamingMessageType
import org.springframework.http.codec.ServerSentEvent

object SseLifecycleEvents {
    val START =
        ServerSentEvent.builder(AlarmingEventStreamingMessage.State.Started)
            .event(StreamingMessageType.SSE_STREAM_STATE.value)
            .build()

    val COMPLETION =
        ServerSentEvent.builder(AlarmingEventStreamingMessage.State.Completed)
            .event(StreamingMessageType.SSE_STREAM_STATE.value)
            .build()

    val HEARTBEAT =
        ServerSentEvent.builder<Nothing>()
            .event(StreamingMessageType.HEARTBEAT.value)
            .build()
}
