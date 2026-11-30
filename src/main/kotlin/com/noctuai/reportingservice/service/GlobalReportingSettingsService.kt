package com.noctuai.reportingservice.service

import com.noctuai.reportingservice.mapper.toModel
import com.noctuai.reportingservice.model.settings.GlobalReportingSettings
import com.noctuai.reportingservice.repository.GlobalReportingSettingsRepository
import com.noctuai.reportingservice.util.saveIn
import org.springframework.stereotype.Service

@Service
class GlobalReportingSettingsService(
    private val globalReportingSettingsRepository: GlobalReportingSettingsRepository
) {
    private var cachedSettings = globalReportingSettingsRepository.retrieve().toModel()

    fun getSettings() = cachedSettings

    fun updateSettings(newSettings: GlobalReportingSettings) {
        val settingsFromDB = globalReportingSettingsRepository.retrieve().apply {
            videoCapturePaddingTimeSeconds = newSettings.videoCapturePaddingTimeSeconds
            dataRetentionTimeDays = newSettings.dataRetentionTimeDays
        }
        settingsFromDB.saveIn(globalReportingSettingsRepository)
        cachedSettings = newSettings
    }
}
