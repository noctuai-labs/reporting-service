package com.noctuai.reportingservice.repository

import com.noctuai.reportingservice.entity.AlarmingEventEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface AlarmingEventRepository : JpaRepository<AlarmingEventEntity, UUID>, FilterableAlarmingEventRepository
