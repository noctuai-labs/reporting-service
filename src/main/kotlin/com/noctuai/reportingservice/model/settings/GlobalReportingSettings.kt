package com.noctuai.reportingservice.model.settings

data class GlobalReportingSettings(
    val videoCapturePaddingTimeSeconds: Int,
    val dataRetentionTimeDays: Int
)
