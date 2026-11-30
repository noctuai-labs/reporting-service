package com.noctuai.reportingservice.model.alarmingevent.streaming

import com.noctuai.reportingservice.exception.MissingParameterException
import com.noctuai.reportingservice.model.common.AnalyticsType
import java.time.OffsetDateTime

sealed interface AlarmingFilterDetails {
    val streamIds: Set<String>?
    val analyticsTypes: Set<AnalyticsType>?
    val tagIds: Set<String>?
    val favouriteOnly: Boolean
    val ignoredInclusion: AlarmingEventIgnoredInclusion
    val resolvedInclusion: AlarmingEventResolvedInclusion

    data class LiveMode(
        override val streamIds: Set<String>?,
        override val analyticsTypes: Set<AnalyticsType>?,
        override val tagIds: Set<String>?,
        override val favouriteOnly: Boolean,
        override val ignoredInclusion: AlarmingEventIgnoredInclusion,
        override val resolvedInclusion: AlarmingEventResolvedInclusion
    ) : AlarmingFilterDetails

    data class PastTime(
        override val streamIds: Set<String>?,
        override val analyticsTypes: Set<AnalyticsType>?,
        override val tagIds: Set<String>?,
        override val favouriteOnly: Boolean,
        override val ignoredInclusion: AlarmingEventIgnoredInclusion,
        override val resolvedInclusion: AlarmingEventResolvedInclusion,
        val timeFrameFrom: OffsetDateTime,
        val timeFrameTo: OffsetDateTime
    ) : AlarmingFilterDetails

    companion object {
        fun build(
            streamIds: Set<String>?,
            analyticsTypes: Set<AnalyticsType>?,
            tagIds: Set<String>?,
            favouriteOnly: Boolean,
            ignoredInclusion: AlarmingEventIgnoredInclusion,
            resolvedInclusion: AlarmingEventResolvedInclusion,
            liveMode: Boolean,
            timeFrameFrom: OffsetDateTime?,
            timeFrameTo: OffsetDateTime?
        ) = when (liveMode) {
            true -> LiveMode(
                streamIds = streamIds,
                analyticsTypes = analyticsTypes,
                tagIds = tagIds,
                favouriteOnly = favouriteOnly,
                ignoredInclusion = ignoredInclusion,
                resolvedInclusion = resolvedInclusion
            )

            false -> PastTime(
                streamIds = streamIds,
                analyticsTypes = analyticsTypes,
                tagIds = tagIds,
                favouriteOnly = favouriteOnly,
                ignoredInclusion = ignoredInclusion,
                resolvedInclusion = resolvedInclusion,
                timeFrameFrom = timeFrameFrom ?: throw MissingParameterException("timeFrameFrom"),
                timeFrameTo = timeFrameTo ?: throw MissingParameterException("timeFrameTo")
            )
        }
    }
}

enum class AlarmingEventIgnoredInclusion {
    IGNORED,
    UNIGNORED,
    ALL
}

enum class AlarmingEventResolvedInclusion {
    RESOLVED,
    UNRESOLVED,
    ALL,
}
