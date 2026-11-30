package com.noctuai.reportingservice.integrationtest.alarmingevent

import com.noctuai.reportingservice.configuration.properties.KafkaOutboundTopics
import com.noctuai.reportingservice.entity.AlarmingEventEntity
import com.noctuai.reportingservice.integrationtest.base.BaseIntegrationTest
import com.noctuai.reportingservice.integrationtest.setup.FullIntegrationSetup
import com.noctuai.reportingservice.integrationtest.util.TestKafkaConsumerFactory
import com.noctuai.reportingservice.integrationtest.util.TestKafkaTemplate
import com.noctuai.reportingservice.integrationtest.util.atMost
import com.noctuai.reportingservice.integrationtest.util.collection.createSampleAlarmingEventsForAllSupportedTypes
import com.noctuai.reportingservice.integrationtest.util.createTestConsumer
import com.noctuai.reportingservice.integrationtest.util.untilCompleted
import com.noctuai.reportingservice.integrationtest.util.usingSimpleOffsetDateTimeComparator
import com.noctuai.reportingservice.integrationtest.util.withSimpleOffsetDateTimeComparator
import com.noctuai.reportingservice.mapper.alarmingevent.toReportFrameRequest
import com.noctuai.reportingservice.mapper.alarmingevent.toReportVideRequest
import com.noctuai.reportingservice.model.alarmingevent.AlarmingEventDTO
import com.noctuai.reportingservice.model.renderer.ReportFrameRequest
import com.noctuai.reportingservice.model.renderer.ReportVideoRequest
import com.noctuai.reportingservice.repository.AlarmingEventRepository
import com.noctuai.reportingservice.repository.GlobalReportingSettingsRepository
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.kotlin.await
import org.junit.jupiter.api.Test
import kotlin.time.Duration.Companion.seconds

class AlarmingEventListenerIT(
    private val testKafkaTemplate: TestKafkaTemplate,
    private val alarmingEventRepository: AlarmingEventRepository,
    private val globalReportingSettingsRepository: GlobalReportingSettingsRepository,
    kafkaOutboundTopics: KafkaOutboundTopics,
    testKafkaConsumerFactory: TestKafkaConsumerFactory,
    fullIntegrationSetup: FullIntegrationSetup
) : BaseIntegrationTest(fullIntegrationSetup) {
    private val frameRequestConsumer =
        testKafkaConsumerFactory.createTestConsumer<ReportFrameRequest>(kafkaOutboundTopics.reportFrameRequest)
    private val videoRequestConsumer =
        testKafkaConsumerFactory.createTestConsumer<ReportVideoRequest>(kafkaOutboundTopics.reportVideoRequest)

    @Test
    fun `should properly persist incoming alarming events and send proper kafka frame and video requests`() {
        // Given
        val events = createSampleAlarmingEventsForAllSupportedTypes()

        // When
        events.forEach {
            testKafkaTemplate.sendAlarmingEvent(it)
        }

        // Then
        await.atMost(10.seconds).untilCompleted {
            val persistedEvents = retrieveAndAssertProperlyPersistedEvents(events)
            assertProperlySentFrameRequests(persistedEvents)
            assertProperlySentVideoRequests(persistedEvents)
        }
    }

    private fun retrieveAndAssertProperlyPersistedEvents(sentEvents: List<AlarmingEventDTO>): List<AlarmingEventEntity> {
        val allEntities = alarmingEventRepository.findAll().sortedBy { it.telemetryTimestamp }

        assertThat(allEntities)
            .hasSameSizeAs(sentEvents)
            .zipSatisfy(sentEvents) { entity, sentEvent ->
                assertThat(entity.streamId).isEqualTo(sentEvent.streamId)
                assertThat(entity.eventType).isEqualTo(sentEvent.eventType)
                assertThat(entity.telemetryTimestamp)
                    .usingSimpleOffsetDateTimeComparator()
                    .isEqualTo(sentEvent.telemetryTimestamp)
                assertThat(entity.analyticsType).isEqualTo(sentEvent.analyticsType)
                assertThat(entity.eventData)
                    .usingRecursiveComparison()
                    .withSimpleOffsetDateTimeComparator()
                    .isEqualTo(sentEvent)
            }

        return allEntities
    }

    private fun assertProperlySentFrameRequests(persistedEvents: List<AlarmingEventEntity>) {
        val entitiesById = persistedEvents.associateBy { it.id.toString() }
        val frameRequests = frameRequestConsumer.getUpdatedRecords()
        assertThat(frameRequests)
            .hasSize(persistedEvents.size)
            .allSatisfy { request ->
                val correspondingEntity = entitiesById[request.alarmId]!!
                assertThat(request).isEqualTo(correspondingEntity.toExpectedFrameRequest())
            }
    }

    private fun assertProperlySentVideoRequests(persistedEvents: List<AlarmingEventEntity>) {
        val entitiesById = persistedEvents.associateBy { it.id.toString() }
        val expectedPaddingTimeSeconds = globalReportingSettingsRepository.retrieve().videoCapturePaddingTimeSeconds
        val videoRequests = videoRequestConsumer.getUpdatedRecords()
        assertThat(videoRequests)
            .hasSameSizeAs(persistedEvents)
            .allSatisfy { request ->
                val correspondingEntity = entitiesById[request.alarmId]!!
                assertThat(request).isEqualTo(correspondingEntity.toExpectedVideoRequest(expectedPaddingTimeSeconds))
            }
    }

    private fun AlarmingEventEntity.toExpectedFrameRequest() = eventData.toReportFrameRequest(id.toString())

    private fun AlarmingEventEntity.toExpectedVideoRequest(paddingTimeSeconds: Int) =
        eventData.toReportVideRequest(id.toString(), paddingTimeSeconds)
}
