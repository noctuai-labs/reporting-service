package com.noctuai.reportingservice.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

private const val TABLE_NAME = "global_reporting_settings"

@Entity
@Table(name = TABLE_NAME)
class GlobalReportingSettingsEntity private constructor(
    var videoCapturePaddingTimeSeconds: Int,
    var dataRetentionTimeDays: Int
) : BaseEntity() {
    companion object {
        const val DEFAULT_VIDEO_CAPTURE_PADDING_TIME_SECONDS = 5
        const val DATA_RETENTION_TIME_DAYS = 7
    }

    override fun toString(): String = "GlobalReportingSettingsEntity(" +
        "id=$id, " +
        "videoCapturePaddingTimeSeconds=$videoCapturePaddingTimeSeconds, " +
        "dataRetentionTimeDays=$dataRetentionTimeDays, " +
        "version=$version, " +
        "createdAt=$createdAt, " +
        "updatedAt=$updatedAt" +
        ")"
}
