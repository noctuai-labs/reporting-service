package com.noctuai.reportingservice.configuration.properties

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("application.sse")
data class SseProperties(
    val heartbeat: SseHeartbeatProperties
)

data class SseHeartbeatProperties(
    val intervalMillis: Long
)
