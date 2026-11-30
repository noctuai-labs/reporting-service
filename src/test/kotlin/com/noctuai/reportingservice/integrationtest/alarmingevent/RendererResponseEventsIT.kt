package com.noctuai.reportingservice.integrationtest.alarmingevent

import com.noctuai.reportingservice.integrationtest.base.BaseIntegrationTest
import com.noctuai.reportingservice.integrationtest.setup.FullIntegrationSetup
import com.noctuai.reportingservice.integrationtest.sources.RendererResponseEventSource
import com.noctuai.reportingservice.integrationtest.sources.RendererResponseEventSource.ReportFrameResponseInput
import com.noctuai.reportingservice.integrationtest.sources.RendererResponseEventSource.ReportVideoResponseInput
import com.noctuai.reportingservice.integrationtest.util.TestKafkaTemplate
import com.noctuai.reportingservice.integrationtest.util.atMost
import com.noctuai.reportingservice.integrationtest.util.collection.createRandomAlarmingEvent
import com.noctuai.reportingservice.integrationtest.util.untilCompleted
import com.noctuai.reportingservice.mapper.alarmingevent.toEntity
import com.noctuai.reportingservice.repository.AlarmingEventRepository
import com.noctuai.reportingservice.util.saveIn
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.kotlin.await
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.data.repository.findByIdOrNull
import kotlin.time.Duration.Companion.seconds

class RendererResponseEventsIT(
    private val alarmingEventRepository: AlarmingEventRepository,
    private val testKafkaTemplate: TestKafkaTemplate,
    fullIntegrationSetup: FullIntegrationSetup
) : BaseIntegrationTest(fullIntegrationSetup) {

    @ParameterizedTest
    @MethodSource("reportFrameResponseSource")
    fun `should properly handle report frame response and update entity accordingly`(input: ReportFrameResponseInput) {
        // Given
        val existingAlarmEntity = createRandomAlarmingEvent().toEntity().saveIn(alarmingEventRepository)
        val reportFrameResponse = input.responseCreator(existingAlarmEntity.id.toString())

        // When
        testKafkaTemplate.sendReportFrameResponse(reportFrameResponse)

        // Then
        await.atMost(10.seconds).untilCompleted {
            val entity = alarmingEventRepository.findByIdOrNull(existingAlarmEntity.id)!!
            assertThat(entity.image).isEqualTo(input.expectedImageResourceInEntity)
            assertThat(entity.thumbnail).isEqualTo(input.expectedThumbnailResourceInEntity)
        }
    }

    @ParameterizedTest
    @MethodSource("reportVideoResponseSource")
    fun `should properly handle report video response and update entity accordingly`(input: ReportVideoResponseInput) {
        // Given
        val existingAlarmEntity = createRandomAlarmingEvent().toEntity().saveIn(alarmingEventRepository)
        val reportVideoResponse = input.responseCreator(existingAlarmEntity.id.toString())

        // When
        testKafkaTemplate.sendReportVideoResponse(reportVideoResponse)

        // Then
        await.atMost(10.seconds).untilCompleted {
            val entity = alarmingEventRepository.findByIdOrNull(existingAlarmEntity.id)!!
            assertThat(entity.video).isEqualTo(input.expectedVideoResourceInEntity)
        }
    }

    private fun reportFrameResponseSource() = RendererResponseEventSource.frameSource()

    private fun reportVideoResponseSource() = RendererResponseEventSource.videSource()
}
