package com.noctuai.reportingservice.integrationtest.sources

import com.noctuai.reportingservice.entity.RenderedResource
import com.noctuai.reportingservice.integrationtest.util.collection.randomPathString
import com.noctuai.reportingservice.model.renderer.ReportFrameResponse
import com.noctuai.reportingservice.model.renderer.ReportVideoResponse
import org.apache.commons.lang3.RandomStringUtils
import org.junit.jupiter.api.Named

object RendererResponseEventSource {
    fun frameSource() = listOf(
        reportFrameSuccess(),
        reportFrameFailure()
    )

    fun videSource() = listOf(
        reportVideoSuccess(),
        reportVideoFailure()
    )

    private fun reportFrameSuccess(): Named<ReportFrameResponseInput> {
        val originalSizeFramePath = randomPathString() + "image.png"
        val thumbnailFramePath = randomPathString() + "thumbnail.png"
        val responseCreator = { alarmId: String ->
            ReportFrameResponse.Success(
                alarmId = alarmId,
                originalSizeFramePath = originalSizeFramePath,
                thumbnailFramePath = thumbnailFramePath
            )
        }
        val expectedImageResourceInEntity = RenderedResource.Available(originalSizeFramePath)
        val expectedThumbnailResourceInEntity = RenderedResource.Available(thumbnailFramePath)

        return Named.named(
            "Successful response",
            ReportFrameResponseInput(
                responseCreator = responseCreator,
                expectedImageResourceInEntity = expectedImageResourceInEntity,
                expectedThumbnailResourceInEntity = expectedThumbnailResourceInEntity
            )
        )
    }

    private fun reportFrameFailure(): Named<ReportFrameResponseInput> {
        val failureReason = RandomStringUtils.randomAlphanumeric(20)
        val responseCreator = { alarmId: String ->
            ReportFrameResponse.Failure(alarmId = alarmId, failureReason = failureReason)
        }
        val expectedResourceInEntity = RenderedResource.NotAvailable(failureReason)

        return Named.named(
            "Failure response",
            ReportFrameResponseInput(
                responseCreator = responseCreator,
                expectedImageResourceInEntity = expectedResourceInEntity,
                expectedThumbnailResourceInEntity = expectedResourceInEntity
            )
        )
    }

    private fun reportVideoSuccess(): Named<ReportVideoResponseInput> {
        val videoPath = randomPathString() + "video.mp4"
        val responseCreator = { alarmId: String ->
            ReportVideoResponse.Success(alarmId = alarmId, videoPath = videoPath)
        }
        val expectedResource = RenderedResource.Available(videoPath)

        return Named.named(
            "Successful response",
            ReportVideoResponseInput(
                responseCreator = responseCreator,
                expectedVideoResourceInEntity = expectedResource,
            )
        )
    }

    private fun reportVideoFailure(): Named<ReportVideoResponseInput> {
        val failureReason = RandomStringUtils.randomAlphanumeric(20)
        val responseCreator = { alarmId: String ->
            ReportVideoResponse.Failure(alarmId = alarmId, failureReason = failureReason)
        }
        val expectedResource = RenderedResource.NotAvailable(failureReason)

        return Named.named(
            "Failure response",
            ReportVideoResponseInput(
                responseCreator = responseCreator,
                expectedVideoResourceInEntity = expectedResource,
            )
        )
    }

    data class ReportFrameResponseInput(
        val responseCreator: (alarmId: String) -> ReportFrameResponse,
        val expectedImageResourceInEntity: RenderedResource,
        val expectedThumbnailResourceInEntity: RenderedResource
    )

    data class ReportVideoResponseInput(
        val responseCreator: (alarmId: String) -> ReportVideoResponse,
        val expectedVideoResourceInEntity: RenderedResource
    )
}
