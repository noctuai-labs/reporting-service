package com.noctuai.reportingservice.mapper

import com.noctuai.reportingservice.entity.GlobalReportingSettingsEntity
import com.noctuai.reportingservice.model.settings.GlobalReportingSettings
import generated.com.noctuai.reportingservice.model.GlobalReportingSettingsResponse
import generated.com.noctuai.reportingservice.model.GlobalReportingSettingsUpdateRequest

fun GlobalReportingSettingsEntity.toModel() = GlobalReportingSettings(
    videoCapturePaddingTimeSeconds = videoCapturePaddingTimeSeconds,
    dataRetentionTimeDays = dataRetentionTimeDays
)

fun GlobalReportingSettings.toResponseModel() = GlobalReportingSettingsResponse(
    videoCapturePaddingTimeSeconds = videoCapturePaddingTimeSeconds,
    dataRetentionTimeDays = dataRetentionTimeDays
)

fun GlobalReportingSettingsUpdateRequest.toModel() = GlobalReportingSettings(
    videoCapturePaddingTimeSeconds = videoCapturePaddingTimeSeconds,
    dataRetentionTimeDays = dataRetentionTimeDays
)
