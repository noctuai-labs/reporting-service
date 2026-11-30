package com.noctuai.reportingservice.controller

import com.noctuai.reportingservice.mapper.toModel
import com.noctuai.reportingservice.mapper.toResponseModel
import com.noctuai.reportingservice.service.GlobalReportingSettingsService
import com.noctuai.reportingservice.util.RestScope
import generated.com.noctuai.reportingservice.api.SettingsApi
import generated.com.noctuai.reportingservice.model.GlobalReportingSettingsResponse
import generated.com.noctuai.reportingservice.model.GlobalReportingSettingsUpdateRequest
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class GlobalReportingSettingsController(
    private val globalReportingSettingsService: GlobalReportingSettingsService
) : SettingsApi, RestScope {
    private val logger = KotlinLogging.logger { }

    override fun getSettings(): ResponseEntity<GlobalReportingSettingsResponse> {
        logger.info { "Received request to retrieve global reporting settings" }
        return globalReportingSettingsService.getSettings()
            .toResponseModel()
            .toResponseEntity()
    }

    override fun updateSettings(
        globalReportingSettingsUpdateRequest: GlobalReportingSettingsUpdateRequest
    ): ResponseEntity<Unit> {
        logger.info { "Received request to update global reporting settings: $globalReportingSettingsUpdateRequest" }
        globalReportingSettingsService.updateSettings(globalReportingSettingsUpdateRequest.toModel())
        return noContentResponseEntity()
    }
}
