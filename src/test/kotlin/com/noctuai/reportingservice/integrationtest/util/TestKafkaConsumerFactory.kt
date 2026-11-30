package com.noctuai.reportingservice.integrationtest.util

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonTypeRef
import com.noctuai.reportingservice.configuration.KAFKA_OBJECT_MAPPER
import com.noctuai.reportingservice.integrationtest.setup.TestSetup
import org.apache.kafka.clients.consumer.Consumer
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.DefaultKafkaConsumerFactory
import org.springframework.stereotype.Component
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

@Component
class TestKafkaConsumerFactory(
    originalConsumerFactory: ConsumerFactory<String, Any>,
    @Qualifier(KAFKA_OBJECT_MAPPER) private val objectMapper: ObjectMapper
) : TestSetup {

    override fun afterEach() {
        consumers.forEach { it.clear() }
    }

    private val consumers = mutableListOf<TestKafkaConsumer<*>>()
    private val testKafkaFactory =
        DefaultKafkaConsumerFactory<String, String>(originalConsumerFactory.configurationProperties)

    fun <T : Any> createTestConsumer(subscribedTopic: String, payloadTypeRef: TypeReference<T>) = TestKafkaConsumer(
        originalConsumer = testKafkaFactory.createConsumer(UUID.randomUUID().toString(), ""),
        subscribedTopic = subscribedTopic,
        typeRef = payloadTypeRef,
        objectMapper = objectMapper
    ).also { consumers += it }
}

inline fun <reified T : Any> TestKafkaConsumerFactory.createTestConsumer(subscribedTopic: String) =
    createTestConsumer(subscribedTopic, jacksonTypeRef<T>())

class TestKafkaConsumer<T : Any>(
    private val originalConsumer: Consumer<String, String>,
    private val typeRef: TypeReference<T>,
    private val objectMapper: ObjectMapper,
    subscribedTopic: String
) {

    init {
        originalConsumer.subscribe(listOf(subscribedTopic))
    }

    private val records = mutableListOf<T>()

    fun getUpdatedRecords(pollDuration: Duration = 2.seconds): List<T> {
        originalConsumer.poll(pollDuration.toJavaDuration())
            .map { objectMapper.readValue(it.value(), typeRef) }
            .also { newRecords -> records += newRecords }
        return records.toList()
    }

    fun clear() {
        records.clear()
    }
}
