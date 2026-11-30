package com.noctuai.reportingservice.repository

import com.noctuai.reportingservice.entity.GlobalReportingSettingsEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface GlobalReportingSettingsRepository : JpaRepository<GlobalReportingSettingsEntity, UUID> {

    @Query("select grs from GlobalReportingSettingsEntity grs")
    fun retrieve(): GlobalReportingSettingsEntity
}
