package com.noctuai.reportingservice.service.alarmingevent.streaming

import com.noctuai.reportingservice.client.NctStandaloneClientService
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingEventStreamingItem
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingFilterDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.springframework.stereotype.Service

@Service
class AlarmingEventStreamingService(
    private val nctStandaloneClientService: NctStandaloneClientService,
    private val liveModeAlarmingEventService: LiveModeAlarmingEventService,
    private val pastTimeAlarmingEventService: PastTimeAlarmingEventService
) {

    fun getAlarmingEventsStream(filterDetails: AlarmingFilterDetails): Flow<AlarmingEventStreamingItem> = flow {
        val allStreams = nctStandaloneClientService.getAllStreams()
        when (filterDetails) {
            is AlarmingFilterDetails.LiveMode ->
                liveModeAlarmingEventService.getLiveModeAlarmingEvents(filterDetails, allStreams).collect { emit(it) }

            is AlarmingFilterDetails.PastTime ->
                pastTimeAlarmingEventService.getPastTimeAlarmingEvents(filterDetails, allStreams).forEach { emit(it) }
        }
    }
}
