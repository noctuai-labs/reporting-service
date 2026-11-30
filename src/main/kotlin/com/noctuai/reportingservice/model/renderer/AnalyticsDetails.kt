package com.noctuai.reportingservice.model.renderer

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.noctuai.reportingservice.model.common.AnalyticsType

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.EXISTING_PROPERTY,
    visible = true,
    property = "analyticsType"
)
@JsonSubTypes(
    JsonSubTypes.Type(FallDetectionAnalyticsDetails::class, name = "FallDetection"),
    JsonSubTypes.Type(FireSmokeAnalyticsDetails::class, names = ["FireSmoke", "FireSmokeTunnel"]),
    JsonSubTypes.Type(PPEAnalyticsDetails::class, name = "PPE"),
    JsonSubTypes.Type(FlareInspectionAnalyticsDetails::class, name = "FlareInspection"),
    JsonSubTypes.Type(IntruderDetectionAnalyticsDetails::class, name = "IntruderDetection"),
)
sealed interface AnalyticsDetails {
    val analyticsType: AnalyticsType
    val eventType: RendererEventType
}

data object FallDetectionAnalyticsDetails : AnalyticsDetails {
    override val analyticsType = AnalyticsType.FallDetection
    override val eventType: RendererEventType = RendererEventType.Fall
}

data object IntruderDetectionAnalyticsDetails : AnalyticsDetails {
    override val analyticsType = AnalyticsType.IntruderDetection
    override val eventType = RendererEventType.Intruder
}

data class FireSmokeAnalyticsDetails(
    override val eventType: RendererEventType.FireSmokeBased,
    override val analyticsType: AnalyticsType
) : AnalyticsDetails

data class PPEAnalyticsDetails(
    override val eventType: RendererEventType.PPE
) : AnalyticsDetails {
    override val analyticsType = AnalyticsType.PPE
}

data class FlareInspectionAnalyticsDetails(
    override val eventType: RendererEventType.FireSmokeBased,
    val zoneId: String
) : AnalyticsDetails {
    override val analyticsType = AnalyticsType.FlareInspection
}
