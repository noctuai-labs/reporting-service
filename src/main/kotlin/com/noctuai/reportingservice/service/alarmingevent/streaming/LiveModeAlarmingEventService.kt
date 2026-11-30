package com.noctuai.reportingservice.service.alarmingevent.streaming

import com.noctuai.reportingservice.entity.AlarmingEventEntity
import com.noctuai.reportingservice.mapper.alarmingevent.getEffectiveStreamIds
import com.noctuai.reportingservice.mapper.alarmingevent.toNewStreamingItem
import com.noctuai.reportingservice.mapper.alarmingevent.toUpdatedStreamingItem
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingEventIgnoredInclusion
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingEventResolvedInclusion
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingEventStreamingItem
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingFilterDetails
import com.noctuai.reportingservice.model.common.SimpleStreamData
import com.noctuai.reportingservice.service.alarmingevent.AlarmingEventNotificationHandler
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.springframework.stereotype.Service
import java.util.concurrent.ConcurrentHashMap

private fun interface AlarmingEntityFilter : (AlarmingEventEntity) -> Boolean

@Service
class LiveModeAlarmingEventService : AlarmingEventNotificationHandler {
    private val logger = KotlinLogging.logger { }
    private val backgroundScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val newEventsChannels = ConcurrentHashMap<AlarmingEntityFilter, SendChannel<AlarmingEventEntity>>()
    private val updatedEventsChannels = ConcurrentHashMap<AlarmingEntityFilter, SendChannel<AlarmingEventEntity>>()

    fun getLiveModeAlarmingEvents(
        filterDetails: AlarmingFilterDetails.LiveMode,
        allStreams: Iterable<SimpleStreamData>
    ): Flow<AlarmingEventStreamingItem> = flow {
        val entityFilter = filterDetails.toFunctionalEntityFilter(allStreams)
        val newEventsFlow = createNewAlarmsFlow(entityFilter, allStreams)
        val updatedEventsFlow = createUpdatedAlarmsFlow(entityFilter)
        merge(newEventsFlow, updatedEventsFlow).collect { emit(it) }
    }

    private fun createNewAlarmsFlow(
        entityFilter: AlarmingEntityFilter,
        allStreams: Iterable<SimpleStreamData>
    ): Flow<AlarmingEventStreamingItem.New> {
        val allStreamsById = allStreams.associateBy { it.id }
        return channelFlow {
            newEventsChannels[entityFilter] = channel
            awaitClose { newEventsChannels -= entityFilter }
        }.mapNotNull { entity ->
            allStreamsById[entity.streamId]?.let { entity.toNewStreamingItem(it) }
        }.onEach { logger.debug { "Emitting new alarming item for alarm ID ${it.alarmId}" } }
    }

    private fun createUpdatedAlarmsFlow(entityFilter: AlarmingEntityFilter): Flow<AlarmingEventStreamingItem.Update> =
        channelFlow {
            updatedEventsChannels[entityFilter] = channel
            awaitClose { updatedEventsChannels -= entityFilter }
        }.map {
            it.toUpdatedStreamingItem()
        }.onEach { logger.debug { "Emitting updated alarming event for alarm ID ${it.alarmId}" } }

    override fun handleNewAlarmingEvent(newEntity: AlarmingEventEntity) {
        backgroundScope.launch {
            newEventsChannels.forEach { (filter, channel) ->
                if (filter(newEntity)) {
                    logger.debug {
                        "Matched alarming entity filter for new alarming entity with ID ${newEntity.id}," +
                            " sending update to the channel"
                    }
                    channel.send(newEntity)
                }
            }
        }
    }

    override fun handleResourceUpdateOfAlarmingEvent(updatedEntity: AlarmingEventEntity) {
        backgroundScope.launch {
            updatedEventsChannels.forEach { (filter, channel) ->
                if (filter(updatedEntity)) {
                    logger.debug {
                        "Matched alarming entity filter for updated alarming entity with ID ${updatedEntity.id}," +
                            " sending update to the channel"
                    }
                    channel.send(updatedEntity)
                }
            }
        }
    }

    private fun AlarmingFilterDetails.LiveMode.toFunctionalEntityFilter(
        allStreams: Iterable<SimpleStreamData>
    ): AlarmingEntityFilter {
        val effectiveStreamIds = getEffectiveStreamIds(allStreams = allStreams)
        val streamIdFilter = effectiveStreamIds?.let { ids -> AlarmingEntityFilter { it.streamId in ids } }
        val analyticsTypesFilter = analyticsTypes?.let { types -> AlarmingEntityFilter { it.analyticsType in types } }
        val favouriteFilter = if (favouriteOnly) AlarmingEntityFilter { it.isFavourite } else null
        val ignoredFilter = ignoredInclusion.toEntityFilterOrNull()
        val resolvedFilter = resolvedInclusion.toEntityFilterOrNull()
        val presentFilters = listOfNotNull(
            streamIdFilter,
            analyticsTypesFilter,
            favouriteFilter,
            ignoredFilter,
            resolvedFilter
        )
        return AlarmingEntityFilter { entity -> presentFilters.all { it(entity) } }
    }

    private fun AlarmingEventIgnoredInclusion.toEntityFilterOrNull() = when (this) {
        AlarmingEventIgnoredInclusion.IGNORED -> AlarmingEntityFilter { it.isIgnored }
        AlarmingEventIgnoredInclusion.UNIGNORED -> AlarmingEntityFilter { !it.isIgnored }
        AlarmingEventIgnoredInclusion.ALL -> null
    }

    private fun AlarmingEventResolvedInclusion.toEntityFilterOrNull() = when (this) {
        AlarmingEventResolvedInclusion.RESOLVED -> AlarmingEntityFilter { it.isResolved }
        AlarmingEventResolvedInclusion.UNRESOLVED -> AlarmingEntityFilter { !it.isResolved }
        AlarmingEventResolvedInclusion.ALL -> null
    }
}
