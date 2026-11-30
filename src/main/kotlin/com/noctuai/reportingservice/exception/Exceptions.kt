package com.noctuai.reportingservice.exception

import java.util.UUID

abstract class ApplicationException(
    override val message: String,
    override val cause: Throwable? = null,
    val traceId: String = UUID.randomUUID().toString()
) : RuntimeException(message, cause)

class ResourceNotFoundException(
    message: String,
    cause: Throwable? = null
) : ApplicationException(message, cause)

class MissingParameterException(
    val parameterName: String,
    message: String = "Missing required parameter $parameterName",
) : ApplicationException(message)
