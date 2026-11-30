package com.noctuai.reportingservice.integrationtest.alarmingevent

import com.noctuai.reportingservice.entity.AlarmingEventEntity
import com.noctuai.reportingservice.integrationtest.base.BaseIntegrationTest
import com.noctuai.reportingservice.integrationtest.setup.FullIntegrationSetup
import com.noctuai.reportingservice.integrationtest.sources.AlarmingEventUpdateSource
import com.noctuai.reportingservice.integrationtest.sources.AlarmingEventUpdateSource.AlarmingEventUpdateInput
import com.noctuai.reportingservice.integrationtest.util.RestCalls
import com.noctuai.reportingservice.integrationtest.util.collection.createRandomAlarmingEvent
import com.noctuai.reportingservice.integrationtest.util.typedBody
import com.noctuai.reportingservice.integrationtest.util.withSimpleOffsetDateTimeComparator
import com.noctuai.reportingservice.mapper.alarmingevent.toEntity
import com.noctuai.reportingservice.repository.AlarmingEventRepository
import com.noctuai.reportingservice.util.saveIn
import generated.com.noctuai.reportingservice.model.ErrorCode
import generated.com.noctuai.reportingservice.model.ErrorResponse
import generated.com.noctuai.reportingservice.model.PatchAlarmingEventRequest
import io.restassured.module.mockmvc.kotlin.extensions.Extract
import io.restassured.module.mockmvc.kotlin.extensions.Then
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import java.util.UUID
import kotlin.random.Random

class AlarmingEventUpdateIT(
    private val alarmingEventRepository: AlarmingEventRepository,
    fullIntegrationSetup: FullIntegrationSetup
) : BaseIntegrationTest(fullIntegrationSetup) {

    @ParameterizedTest
    @MethodSource("updateSource")
    fun `should properly update alarming event on PATCH call`(input: AlarmingEventUpdateInput) {
        // Given
        val preUpdateAlarmEntity = createRandomAlarmingEvent()
            .toEntity()
            .randomizeUpdatableFlags()
            .saveIn(alarmingEventRepository)
        val expectedUpdateResponse = input.expectedResponseMapping(preUpdateAlarmEntity)

        // When
        val updateResponse = RestCalls.updateAlarmingEvent(
            alarmingEventId = preUpdateAlarmEntity.id.toString(),
            updateRequest = input.updateRequest
        )

        // Then
        assertThat(updateResponse)
            .usingRecursiveComparison()
            .withSimpleOffsetDateTimeComparator()
            .isEqualTo(expectedUpdateResponse)

        val updatedEntity = alarmingEventRepository.findByIdOrNull(preUpdateAlarmEntity.id)!!
        input.postUpdateEntityAssertions(preUpdateAlarmEntity, updatedEntity)
    }

    @Test
    fun `should return proper 404 response when trying to update non-existing alarming event`() {
        // Given
        val nonExistingId = UUID.randomUUID().toString()
        val updateRequest = PatchAlarmingEventRequest(isFavourite = true, isIgnored = false)

        // When
        val errorResponse = RestCalls.When.updateAlarmingEventRequest(
            alarmingEventId = nonExistingId,
            updateRequest = updateRequest
        ) Then {
            status(HttpStatus.NOT_FOUND)
        } Extract { typedBody<ErrorResponse>() }

        // Then
        assertThat(errorResponse.errorCode).isEqualTo(ErrorCode.RESOURCE_NOT_FOUND)
    }

    private fun updateSource() = AlarmingEventUpdateSource.source()

    private fun AlarmingEventEntity.randomizeUpdatableFlags() = apply {
        isResolved = Random.nextBoolean()
        isFavourite = Random.nextBoolean()
        isIgnored = Random.nextBoolean()
    }
}
