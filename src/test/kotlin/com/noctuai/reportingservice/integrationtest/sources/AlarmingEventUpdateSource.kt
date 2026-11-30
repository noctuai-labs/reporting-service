package com.noctuai.reportingservice.integrationtest.sources

import com.noctuai.reportingservice.entity.AlarmingEventEntity
import com.noctuai.reportingservice.mapper.alarmingevent.toResponseModel
import generated.com.noctuai.reportingservice.model.AlarmingEventResponse
import generated.com.noctuai.reportingservice.model.PatchAlarmingEventRequest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.api.Named.named
import kotlin.random.Random

object AlarmingEventUpdateSource {
    fun source() = listOf(
        isFavouriteOnly(),
        isFavouriteAndIsResolved(),
        allFields(),
        noFields()
    )

    private fun isFavouriteOnly(): Named<AlarmingEventUpdateInput> {
        val newIsFavourite = Random.nextBoolean()
        return named(
            "isFavourite only",
            AlarmingEventUpdateInput(
                updateRequest = PatchAlarmingEventRequest(isFavourite = newIsFavourite),
                expectedResponseMapping = {
                    it.toResponseModel().copy(isFavourite = newIsFavourite)
                },
                postUpdateEntityAssertions = { preUpdate, postUpdate ->
                    assertThat(postUpdate.isFavourite).isEqualTo(newIsFavourite)
                    assertThat(postUpdate.isIgnored).isEqualTo(preUpdate.isIgnored)
                    assertThat(postUpdate.isResolved).isEqualTo(preUpdate.isResolved)
                }
            )
        )
    }

    private fun isFavouriteAndIsResolved(): Named<AlarmingEventUpdateInput> {
        val newIsFavourite = Random.nextBoolean()
        val newIsResolved = Random.nextBoolean()
        return named(
            "isFavourite && isResolved",
            AlarmingEventUpdateInput(
                updateRequest = PatchAlarmingEventRequest(isFavourite = newIsFavourite, isResolved = newIsResolved),
                expectedResponseMapping = {
                    it.toResponseModel().copy(
                        isFavourite = newIsFavourite,
                        isResolved = newIsResolved
                    )
                },
                postUpdateEntityAssertions = { preUpdate, postUpdate ->
                    assertThat(postUpdate.isFavourite).isEqualTo(newIsFavourite)
                    assertThat(postUpdate.isIgnored).isEqualTo(preUpdate.isIgnored)
                    assertThat(postUpdate.isResolved).isEqualTo(newIsResolved)
                }
            )
        )
    }

    private fun allFields(): Named<AlarmingEventUpdateInput> {
        val newIsFavourite = Random.nextBoolean()
        val newIsIgnored = Random.nextBoolean()
        val newIsResolved = Random.nextBoolean()

        return named(
            "all fields",
            AlarmingEventUpdateInput(
                updateRequest = PatchAlarmingEventRequest(
                    isFavourite = newIsFavourite,
                    isIgnored = newIsIgnored,
                    isResolved = newIsResolved
                ),
                expectedResponseMapping = {
                    it.toResponseModel().copy(
                        isFavourite = newIsFavourite,
                        isIgnored = newIsIgnored,
                        isResolved = newIsResolved
                    )
                },
                postUpdateEntityAssertions = { _, postUpdate ->
                    assertThat(postUpdate.isFavourite).isEqualTo(newIsFavourite)
                    assertThat(postUpdate.isIgnored).isEqualTo(newIsIgnored)
                    assertThat(postUpdate.isResolved).isEqualTo(newIsResolved)
                }
            ),
        )
    }

    private fun noFields(): Named<AlarmingEventUpdateInput> = named(
        "no fields",
        AlarmingEventUpdateInput(
            updateRequest = PatchAlarmingEventRequest(
                isFavourite = null,
                isIgnored = null,
                isResolved = null
            ),
            expectedResponseMapping = { it.toResponseModel() },
            postUpdateEntityAssertions = { preUpdate, postUpdate ->
                assertThat(postUpdate.isFavourite).isEqualTo(preUpdate.isFavourite)
                assertThat(postUpdate.isIgnored).isEqualTo(preUpdate.isIgnored)
                assertThat(postUpdate.isResolved).isEqualTo(preUpdate.isResolved)
            }
        )
    )

    data class AlarmingEventUpdateInput(
        val updateRequest: PatchAlarmingEventRequest,
        val expectedResponseMapping: (AlarmingEventEntity) -> AlarmingEventResponse,
        val postUpdateEntityAssertions: (originalEntity: AlarmingEventEntity, entityAfterUpdate: AlarmingEventEntity) -> Unit
    )
}
