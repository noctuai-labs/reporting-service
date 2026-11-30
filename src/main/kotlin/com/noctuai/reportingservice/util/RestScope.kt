package com.noctuai.reportingservice.util

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

interface RestScope {
    fun <T> T.toResponseEntity(httpStatus: HttpStatus = HttpStatus.OK) = ResponseEntity(this, httpStatus)

    fun noContentResponseEntity() = ResponseEntity.noContent().build<Unit>()
}
