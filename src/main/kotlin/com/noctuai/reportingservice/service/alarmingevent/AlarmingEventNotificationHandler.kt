package com.noctuai.reportingservice.service.alarmingevent

import com.noctuai.reportingservice.entity.AlarmingEventEntity

interface AlarmingEventNotificationHandler {
    fun handleNewAlarmingEvent(newEntity: AlarmingEventEntity)

    fun handleResourceUpdateOfAlarmingEvent(updatedEntity: AlarmingEventEntity)
}
