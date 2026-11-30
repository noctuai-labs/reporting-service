package com.noctuai.reportingservice.integrationtest.util

import generated.com.noctuai.reportingservice.model.AlarmingEventResponse
import generated.com.noctuai.reportingservice.model.GlobalReportingSettingsResponse
import generated.com.noctuai.reportingservice.model.GlobalReportingSettingsUpdateRequest
import generated.com.noctuai.reportingservice.model.PatchAlarmingEventRequest
import io.restassured.http.ContentType
import io.restassured.module.mockmvc.kotlin.extensions.Extract
import io.restassured.module.mockmvc.kotlin.extensions.Given
import io.restassured.module.mockmvc.kotlin.extensions.Then
import io.restassured.module.mockmvc.kotlin.extensions.When
import org.springframework.http.HttpStatus

object RestCalls {
    private const val SETTINGS_PATH = "/settings"
    private const val ALARMING_EVENTS_PATH = "/alarming-events"

    fun getGlobalReportingSettings(): GlobalReportingSettingsResponse =
        Given {
            contentType(ContentType.JSON)
        } When {
            get(SETTINGS_PATH)
        } Then {
            status(HttpStatus.OK)
        } Extract {
            typedBody()
        }

    fun updateGlobalReportingSettings(newSettings: GlobalReportingSettingsUpdateRequest) {
        Given {
            contentType(ContentType.JSON)
            body(newSettings)
        } When {
            put(SETTINGS_PATH)
        } Then {
            status(HttpStatus.NO_CONTENT)
        }
    }

    fun updateAlarmingEvent(alarmingEventId: String, updateRequest: PatchAlarmingEventRequest): AlarmingEventResponse =
        When.updateAlarmingEventRequest(
            alarmingEventId = alarmingEventId,
            updateRequest = updateRequest
        ) Then {
            status(HttpStatus.OK)
        } Extract {
            typedBody()
        }

    object When {
        fun updateAlarmingEventRequest(alarmingEventId: String, updateRequest: PatchAlarmingEventRequest) =
            Given {
                contentType(ContentType.JSON)
                body(updateRequest)
            } When {
                patch("$ALARMING_EVENTS_PATH/$alarmingEventId")
            }
    }
}
