package com.noctuai.reportingservice.controller.advisor

import com.noctuai.reportingservice.exception.ApplicationException
import com.noctuai.reportingservice.exception.MissingParameterException
import com.noctuai.reportingservice.exception.ResourceNotFoundException
import com.noctuai.reportingservice.util.RestScope
import generated.com.noctuai.reportingservice.model.ErrorCode
import generated.com.noctuai.reportingservice.model.ErrorResponse
import generated.com.noctuai.reportingservice.model.InvalidInputErrorResponse
import generated.com.noctuai.reportingservice.model.ParameterValidationFailure
import generated.com.noctuai.reportingservice.model.ParameterValidationFailureCause
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.util.UUID

@RestControllerAdvice
class ApplicationControllerAdvisor : RestScope {
    private val logger = KotlinLogging.logger { }

    @ExceptionHandler
    fun resourceNotFoundException(exception: ResourceNotFoundException): ResponseEntity<ErrorResponse> {
        logExceptionHandling(exception)
        return ErrorResponse(
            traceId = exception.traceId,
            errorCode = ErrorCode.RESOURCE_NOT_FOUND
        ).toResponseEntity(HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler
    fun methodArgumentNotValidException(exception: MethodArgumentNotValidException): ResponseEntity<InvalidInputErrorResponse> {
        val traceId = UUID.randomUUID().toString()
        logExceptionHandling(exception, traceId)
        val failures = exception.bindingResult.fieldErrors
            .map { ParameterValidationFailure(it.field, ParameterValidationFailureCause.VALIDATION_FAILED) }
        return InvalidInputErrorResponse(
            traceId = traceId,
            errorCode = ErrorCode.INVALID_INPUT_ERROR,
            failures = failures
        ).toResponseEntity(HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler
    fun missingParameterException(exception: MissingParameterException): ResponseEntity<InvalidInputErrorResponse> {
        logExceptionHandling(exception)
        return InvalidInputErrorResponse(
            traceId = exception.traceId,
            errorCode = ErrorCode.INVALID_INPUT_ERROR,
            failures = listOf(
                ParameterValidationFailure(
                    parameterName = exception.parameterName,
                    failureCause = ParameterValidationFailureCause.MISSING
                )
            )
        ).toResponseEntity(HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler
    fun missingServletRequestParameterException(exception: MissingServletRequestParameterException): InvalidInputErrorResponse {
        val traceId = UUID.randomUUID().toString()
        logExceptionHandling(exception, traceId)
        return InvalidInputErrorResponse(
            traceId = traceId,
            errorCode = ErrorCode.INVALID_INPUT_ERROR,
            failures = listOf(
                ParameterValidationFailure(
                    parameterName = exception.parameterName,
                    ParameterValidationFailureCause.MISSING
                )
            )
        )
    }

    private inline fun <reified T : ApplicationException> logExceptionHandling(ex: T) {
        logger.warn(ex) { "Providing error response for ${ex::class.simpleName} with traceId: ${ex.traceId}" }
    }

    private inline fun <reified T : Throwable> logExceptionHandling(ex: T, traceId: String) {
        logger.warn(ex) { "Providing error response for ${ex::class.simpleName} with given traceId: $traceId" }
    }
}
