package com.noctuai.reportingservice.mapper.alarmingevent

import com.noctuai.reportingservice.entity.AlarmingEventEntity
import com.noctuai.reportingservice.entity.RenderedResource
import com.noctuai.reportingservice.model.alarmingevent.AlarmingEventDTO
import com.noctuai.reportingservice.model.alarmingevent.FallDetectionEventDTO
import com.noctuai.reportingservice.model.alarmingevent.FireSmokeEventDTO
import com.noctuai.reportingservice.model.alarmingevent.FireSmokeEventType
import com.noctuai.reportingservice.model.alarmingevent.FlareInspectionEventDTO
import com.noctuai.reportingservice.model.alarmingevent.FlareInspectionEventType
import com.noctuai.reportingservice.model.alarmingevent.IntruderDetectionEventDTO
import com.noctuai.reportingservice.model.alarmingevent.PPEMissingItemEventDTO
import com.noctuai.reportingservice.model.alarmingevent.PPETrackedItem
import com.noctuai.reportingservice.model.renderer.AnalyticsDetails
import com.noctuai.reportingservice.model.renderer.FallDetectionAnalyticsDetails
import com.noctuai.reportingservice.model.renderer.FireSmokeAnalyticsDetails
import com.noctuai.reportingservice.model.renderer.FlareInspectionAnalyticsDetails
import com.noctuai.reportingservice.model.renderer.IntruderDetectionAnalyticsDetails
import com.noctuai.reportingservice.model.renderer.PPEAnalyticsDetails
import com.noctuai.reportingservice.model.renderer.RendererEventType
import com.noctuai.reportingservice.model.renderer.ReportFrameRequest
import com.noctuai.reportingservice.model.renderer.ReportFrameResponse
import com.noctuai.reportingservice.model.renderer.ReportVideoRequest
import com.noctuai.reportingservice.model.renderer.ReportVideoResponse

fun AlarmingEventDTO.toReportFrameRequest(alarmId: String) = ReportFrameRequest(
    alarmId = alarmId,
    vpaStreamId = vpaStreamId,
    timestamp = telemetryTimestamp,
    analyticsDetails = extractAnalyticsDetails()
)

fun AlarmingEventDTO.toReportVideRequest(alarmId: String, videoPaddingSeconds: Int) = ReportVideoRequest(
    alarmId = alarmId,
    vpaStreamId = vpaStreamId,
    timestamp = telemetryTimestamp,
    analyticsDetails = extractAnalyticsDetails(),
    symmetricPaddingTimeSeconds = videoPaddingSeconds
)

fun AlarmingEventEntity.updateWith(reportFrameResponse: ReportFrameResponse) = apply {
    val frameResources = reportFrameResponse.toRenderedFrameResources()
    image = frameResources.originalSizeImage
    thumbnail = frameResources.thumbnail
}

fun AlarmingEventEntity.updateWith(reportVideoResponse: ReportVideoResponse) = apply {
    video = reportVideoResponse.toRenderedVideoResource()
}

private fun AlarmingEventDTO.extractAnalyticsDetails(): AnalyticsDetails = when (this) {
    is FallDetectionEventDTO -> FallDetectionAnalyticsDetails
    is FireSmokeEventDTO -> toFireSmokeAnalyticsDetails()
    is FlareInspectionEventDTO -> toFlareInspectionAnalyticsDetails()
    is PPEMissingItemEventDTO -> toPPEAnalyticsDetails()
    is IntruderDetectionEventDTO -> IntruderDetectionAnalyticsDetails
}

private fun FlareInspectionEventDTO.toFlareInspectionAnalyticsDetails() =
    FlareInspectionAnalyticsDetails(
        eventType = when (flareInspectionEventType) {
            FlareInspectionEventType.FIRE_NOT_DETECTED -> RendererEventType.FireSmokeBased.FIRE
            FlareInspectionEventType.SMOKE_DETECTED -> RendererEventType.FireSmokeBased.SMOKE
        },
        zoneId = zoneId
    )

private fun PPEMissingItemEventDTO.toPPEAnalyticsDetails() =
    PPEAnalyticsDetails(
        eventType = when (missingItemType) {
            PPETrackedItem.VEST -> RendererEventType.PPE.MISSING_VEST
            PPETrackedItem.HARD_HAT -> RendererEventType.PPE.MISSING_HARD_HAT
        }
    )

private fun FireSmokeEventDTO.toFireSmokeAnalyticsDetails() =
    FireSmokeAnalyticsDetails(
        eventType = when (fireSmokeEventType) {
            FireSmokeEventType.FIRE,
            FireSmokeEventType.FIRE_TUNNEL -> RendererEventType.FireSmokeBased.FIRE

            FireSmokeEventType.SMOKE,
            FireSmokeEventType.SMOKE_TUNNEL -> RendererEventType.FireSmokeBased.SMOKE
        },
        analyticsType = analyticsType
    )

private fun ReportFrameResponse.toRenderedFrameResources(): FrameRenderedResources = when (this) {
    is ReportFrameResponse.Failure -> {
        val resource = RenderedResource.NotAvailable(failureReason)
        FrameRenderedResources(originalSizeImage = resource, thumbnail = resource)
    }

    is ReportFrameResponse.Success -> FrameRenderedResources(
        originalSizeImage = RenderedResource.Available(originalSizeFramePath),
        thumbnail = RenderedResource.Available(thumbnailFramePath)
    )
}

private fun ReportVideoResponse.toRenderedVideoResource() = when (this) {
    is ReportVideoResponse.Failure -> RenderedResource.NotAvailable(failureReason)
    is ReportVideoResponse.Success -> RenderedResource.Available(videoPath)
}

private data class FrameRenderedResources(val originalSizeImage: RenderedResource, val thumbnail: RenderedResource)
