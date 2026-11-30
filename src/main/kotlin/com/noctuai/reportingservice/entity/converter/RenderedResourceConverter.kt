package com.noctuai.reportingservice.entity.converter

import com.noctuai.reportingservice.entity.RenderedResource
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

private const val NOT_YET_AVAILABLE_PREFIX = "Not yet available"
private const val NOT_AVAILABLE_PREFIX = "Not available"
private const val AVAILABLE_PREFIX = "Available"
private const val SEPARATOR = ": "

@Converter(autoApply = true)
class RenderedResourceConverter : AttributeConverter<RenderedResource, String> {
    override fun convertToDatabaseColumn(attribute: RenderedResource): String = when (attribute) {
        is RenderedResource.Available -> AVAILABLE_PREFIX + SEPARATOR + attribute.resourcePath
        is RenderedResource.NotAvailable -> NOT_AVAILABLE_PREFIX + SEPARATOR + attribute.reason
        RenderedResource.NotYetAvailable -> NOT_YET_AVAILABLE_PREFIX
    }

    override fun convertToEntityAttribute(dbData: String): RenderedResource = when (dbData.substringBefore(SEPARATOR)) {
        NOT_YET_AVAILABLE_PREFIX -> RenderedResource.NotYetAvailable
        NOT_AVAILABLE_PREFIX -> RenderedResource.NotAvailable(dbData.substringAfter(SEPARATOR))
        AVAILABLE_PREFIX -> RenderedResource.Available(dbData.substringAfter(SEPARATOR))
        else -> error("Unsupported Rendered Resource prefix")
    }
}
