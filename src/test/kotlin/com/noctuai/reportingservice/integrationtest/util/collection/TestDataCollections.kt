package com.noctuai.reportingservice.integrationtest.util.collection

import com.noctuai.reportingservice.model.alarmingevent.BoundingBoxDTO
import com.noctuai.reportingservice.model.alarmingevent.FallDetectionEventDTO
import com.noctuai.reportingservice.model.alarmingevent.FireSmokeEventDTO
import com.noctuai.reportingservice.model.alarmingevent.FireSmokeEventType
import com.noctuai.reportingservice.model.alarmingevent.FlareInspectionEventDTO
import com.noctuai.reportingservice.model.alarmingevent.FlareInspectionEventType
import com.noctuai.reportingservice.model.alarmingevent.IntruderDetectionEventDTO
import com.noctuai.reportingservice.model.alarmingevent.PPEMissingItemEventDTO
import com.noctuai.reportingservice.model.alarmingevent.PPETrackedItem
import com.noctuai.reportingservice.model.alarmingevent.PointDTO
import com.noctuai.reportingservice.model.common.AnalyticsType
import java.time.OffsetDateTime
import java.util.UUID
import kotlin.random.Random
import kotlin.random.nextInt

private val pathCharPool = ('a'..'z') + ('A'..'Z') + listOf('_', '.')

fun randomPathString() = buildString {
    repeat(Random.nextInt(2..10)) {
        repeat(Random.nextInt(5..10)) { append(pathCharPool.random()) }
        append('/')
    }
}

private val alarmingEventCreators = listOf(
    ::createRandomFallDetectionEventDTO,
    ::createRandomPPEMissingItemEventDTO,
    ::createRandomFireSmokeEventDTO,
    ::createRandomFlareInspectionEventDTO,
    ::createRandomIntruderDetectionEventDTO
)

fun createSampleAlarmingEventsForAllSupportedTypes() = alarmingEventCreators.map { it() }

fun createRandomAlarmingEvent() = alarmingEventCreators.random().invoke()

private fun createRandomFlareInspectionEventDTO() = FlareInspectionEventDTO(
    streamId = UUID.randomUUID().toString(),
    vpaStreamId = UUID.randomUUID().toString(),
    telemetryTimestamp = OffsetDateTime.now(),
    zoneId = UUID.randomUUID().toString(),
    detectionBox = createRandomBoundingBoxDTO(),
    flareInspectionEventType = FlareInspectionEventType.entries.random(),
    detectionConfidence = randomBigDecimalFraction()
)

private fun createRandomFireSmokeEventDTO() = FireSmokeEventDTO(
    streamId = UUID.randomUUID().toString(),
    vpaStreamId = UUID.randomUUID().toString(),
    telemetryTimestamp = OffsetDateTime.now(),
    analyticsType = listOf(AnalyticsType.FireSmoke, AnalyticsType.FireSmokeTunnel).random(),
    fireSmokeEventType = FireSmokeEventType.entries.random(),
    detectionConfidence = randomBigDecimalFraction()
)

private fun createRandomPPEMissingItemEventDTO() = PPEMissingItemEventDTO(
    streamId = UUID.randomUUID().toString(),
    vpaStreamId = UUID.randomUUID().toString(),
    telemetryTimestamp = OffsetDateTime.now(),
    missingItemType = PPETrackedItem.HARD_HAT,
    personId = Random.nextInt(0..100_000).toString(),
    detectionBox = createRandomBoundingBoxDTO(),
    personDetectionConfidence = randomBigDecimalFraction(),
    itemDetectionConfidence = randomBigDecimalFraction()
)

private fun createRandomFallDetectionEventDTO() = FallDetectionEventDTO(
    streamId = UUID.randomUUID().toString(),
    vpaStreamId = UUID.randomUUID().toString(),
    fallThreshold = randomBigDecimalFraction(),
    isFallDetected = Random.nextBoolean(),
    fallConfidence = randomBigDecimalFraction(),
    numberOfPeopleOnFrame = Random.nextInt(2..5),
    telemetryTimestamp = OffsetDateTime.now()
)

private fun createRandomIntruderDetectionEventDTO() = IntruderDetectionEventDTO(
    streamId = UUID.randomUUID().toString(),
    vpaStreamId = UUID.randomUUID().toString(),
    telemetryTimestamp = OffsetDateTime.now(),
    detectionConfidence = randomBigDecimalFraction(),
    detectionThreshold = randomBigDecimalFraction()
)

fun createRandomBoundingBoxDTO() = BoundingBoxDTO(
    topLeft = createRandomPointDTO(),
    bottomRight = createRandomPointDTO()
)

private fun createRandomPointDTO() = PointDTO(
    x = randomBigDecimalFraction(),
    y = randomBigDecimalFraction()
)

fun randomBigDecimalFraction() = Random.nextFloat().toBigDecimal()
