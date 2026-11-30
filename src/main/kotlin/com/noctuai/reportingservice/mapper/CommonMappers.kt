package com.noctuai.reportingservice.mapper

import com.noctuai.reportingservice.entity.RenderedResource
import com.noctuai.reportingservice.model.common.AnalyticsType
import com.noctuai.reportingservice.model.common.EventType
import com.noctuai.reportingservice.model.common.SimpleStreamData
import com.noctuai.reportingservice.model.common.StreamTag
import generated.com.noctuai.reportingservice.client.nctstandalone.model.StreamResponse
import generated.com.noctuai.reportingservice.model.RenderedResourceStatus
import generated.com.noctuai.reportingservice.model.AnalyticsType as AnalyticsTypeInApi
import generated.com.noctuai.reportingservice.model.EventType as EventTypeInApi
import generated.com.noctuai.reportingservice.model.RenderedResource as RenderedResourceInApi
import generated.com.noctuai.reportingservice.model.StreamTag as StreamTagInApi

fun AnalyticsTypeInApi.toModel(): AnalyticsType = when (this) {
    AnalyticsTypeInApi.FallDetection -> AnalyticsType.FallDetection
    AnalyticsTypeInApi.BedExit -> AnalyticsType.BedExit
    AnalyticsTypeInApi.PPE -> AnalyticsType.PPE
    AnalyticsTypeInApi.FireSmoke -> AnalyticsType.FireSmoke
    AnalyticsTypeInApi.FireSmokeTunnel -> AnalyticsType.FireSmokeTunnel
    AnalyticsTypeInApi.FlareInspection -> AnalyticsType.FlareInspection
    AnalyticsTypeInApi.IntruderDetection -> AnalyticsType.IntruderDetection
}

fun AnalyticsType.toApiModel(): AnalyticsTypeInApi = when (this) {
    AnalyticsType.FallDetection -> AnalyticsTypeInApi.FallDetection
    AnalyticsType.BedExit -> AnalyticsTypeInApi.BedExit
    AnalyticsType.PPE -> AnalyticsTypeInApi.PPE
    AnalyticsType.FireSmoke -> AnalyticsTypeInApi.FireSmoke
    AnalyticsType.FireSmokeTunnel -> AnalyticsTypeInApi.FireSmokeTunnel
    AnalyticsType.FlareInspection -> AnalyticsTypeInApi.FlareInspection
    AnalyticsType.IntruderDetection -> AnalyticsTypeInApi.IntruderDetection
}

fun EventType.toApiModel(): EventTypeInApi = when (this) {
    EventType.MISSING_VEST -> EventTypeInApi.MISSING_VEST
    EventType.MISSING_HARD_HAT -> EventTypeInApi.MISSING_HARD_HAT
    EventType.FALLEN -> EventTypeInApi.FALLEN
    EventType.FIRE -> EventTypeInApi.FIRE
    EventType.SMOKE -> EventTypeInApi.SMOKE
    EventType.FLARE_FIRE -> EventTypeInApi.FLARE_FIRE
    EventType.FLARE_SMOKE -> EventTypeInApi.FLARE_SMOKE
    EventType.FIRE_TUNNEL -> EventTypeInApi.FIRE_TUNNEL
    EventType.SMOKE_TUNNEL -> EventTypeInApi.SMOKE_TUNNEL
    EventType.BED_EXIT -> EventTypeInApi.BED_EXIT
    EventType.INTRUDER_DETECTION -> EventTypeInApi.INTRUDER_DETECTION
}

fun StreamTag.toApiModel() = StreamTagInApi(tagId = tagId, tagName = tagName)

fun StreamResponse.toSimpleStreamData() = SimpleStreamData(
    id = id,
    name = name,
    tags = assignedTags.map { StreamTag(tagId = it.id.toString(), tagName = it.name) }
)

fun RenderedResource.toApiModel() = when (this) {
    is RenderedResource.Available -> RenderedResourceInApi(status = RenderedResourceStatus.AVAILABLE)
    RenderedResource.NotYetAvailable -> RenderedResourceInApi(status = RenderedResourceStatus.NOT_YET_AVAILABLE)
    is RenderedResource.NotAvailable -> RenderedResourceInApi(
        status = RenderedResourceStatus.NOT_AVAILABLE,
        failureReason = reason
    )
}
