package com.noctuai.reportingservice.service.alarmingevent.streaming

import com.noctuai.reportingservice.mapper.alarmingevent.getEffectiveStreamIds
import com.noctuai.reportingservice.mapper.alarmingevent.toDBFilter
import com.noctuai.reportingservice.mapper.alarmingevent.toNewStreamingItem
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingEventStreamingItem
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingFilterDetails
import com.noctuai.reportingservice.model.common.SimpleStreamData
import com.noctuai.reportingservice.repository.AlarmingEventRepository
import org.springframework.stereotype.Service

@Service
class PastTimeAlarmingEventService(
    private val alarmingEventRepository: AlarmingEventRepository
) {
    fun getPastTimeAlarmingEvents(
        filterDetails: AlarmingFilterDetails.PastTime,
        allStreams: Iterable<SimpleStreamData>,
    ): List<AlarmingEventStreamingItem.New> {
        val allStreamsById = allStreams.associateBy { it.id }
        val effectiveStreamIds = filterDetails.getEffectiveStreamIds(allStreams)
        val dbFilter = filterDetails.toDBFilter(effectiveStreamIds)
        val foundEntities = alarmingEventRepository.findByFilterSortedByTimestamp(dbFilter)

        return foundEntities.mapNotNull { alarmEntity ->
            allStreamsById[alarmEntity.streamId]?.let { alarmEntity.toNewStreamingItem(it) }
        }
    }
}
