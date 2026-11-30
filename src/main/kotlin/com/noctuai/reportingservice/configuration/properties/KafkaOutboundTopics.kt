package com.noctuai.reportingservice.configuration.properties

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("application.kafka.topics.outbound")
class KafkaOutboundTopics(
    val reportFrameRequest: String,
    val reportVideoRequest: String
)
