package com.noctuai.reportingservice.integrationtest.settings

import com.noctuai.reportingservice.entity.GlobalReportingSettingsEntity.Companion.DATA_RETENTION_TIME_DAYS
import com.noctuai.reportingservice.entity.GlobalReportingSettingsEntity.Companion.DEFAULT_VIDEO_CAPTURE_PADDING_TIME_SECONDS
import com.noctuai.reportingservice.integrationtest.base.BaseIntegrationTest
import com.noctuai.reportingservice.integrationtest.setup.FullIntegrationSetup
import com.noctuai.reportingservice.integrationtest.util.RestCalls
import com.noctuai.reportingservice.repository.GlobalReportingSettingsRepository
import generated.com.noctuai.reportingservice.model.GlobalReportingSettingsResponse
import generated.com.noctuai.reportingservice.model.GlobalReportingSettingsUpdateRequest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import kotlin.random.Random
import kotlin.random.nextInt

class GlobalReportingSettingsReadUpdateIT(
    private val globalReportingSettingsRepository: GlobalReportingSettingsRepository,
    fullIntegrationSetup: FullIntegrationSetup
) : BaseIntegrationTest(fullIntegrationSetup) {

    @Test
    fun `should properly retrieve default global reporting settings on GET call`() {
        // Given
        val expectedDefaultSettingsResponse = GlobalReportingSettingsResponse(
            videoCapturePaddingTimeSeconds = DEFAULT_VIDEO_CAPTURE_PADDING_TIME_SECONDS,
            dataRetentionTimeDays = DATA_RETENTION_TIME_DAYS
        )

        // When
        val getResponse = RestCalls.getGlobalReportingSettings()

        // Then
        assertThat(getResponse).isEqualTo(expectedDefaultSettingsResponse)
    }

    @Test
    fun `should properly update global reporting settings on PUT call`() {
        // Given
        val newSettingsBody = GlobalReportingSettingsUpdateRequest(
            videoCapturePaddingTimeSeconds = Random.nextInt(1..DEFAULT_VIDEO_CAPTURE_PADDING_TIME_SECONDS),
            dataRetentionTimeDays = Random.nextInt(1, 100)
        )

        // When
        RestCalls.updateGlobalReportingSettings(newSettingsBody)

        // Then
        val responseOnGet = RestCalls.getGlobalReportingSettings()
        assertThat(responseOnGet.dataRetentionTimeDays).isEqualTo(newSettingsBody.dataRetentionTimeDays)
        assertThat(responseOnGet.videoCapturePaddingTimeSeconds).isEqualTo(newSettingsBody.videoCapturePaddingTimeSeconds)

        val settingsFromDB = globalReportingSettingsRepository.retrieve()
        assertThat(settingsFromDB.dataRetentionTimeDays).isEqualTo(newSettingsBody.dataRetentionTimeDays)
        assertThat(settingsFromDB.videoCapturePaddingTimeSeconds).isEqualTo(newSettingsBody.videoCapturePaddingTimeSeconds)
    }
}
