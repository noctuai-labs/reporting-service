package com.noctuai.reportingservice.configuration.properties

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("application.kafka")
class KafkaConfigurationProperties(
    val bootstrapServers: String,
    val consumer: KafkaConsumerProperties
) {
    class KafkaConsumerProperties(
        val groupId: String,
        val autoOffsetReset: KafkaAutoOffsetReset = KafkaAutoOffsetReset.LATEST
    )
}

enum class KafkaAutoOffsetReset(val configValue: String) {
    EARLIEST("earliest"),
    LATEST("latest"),
    NONE("none")
}
