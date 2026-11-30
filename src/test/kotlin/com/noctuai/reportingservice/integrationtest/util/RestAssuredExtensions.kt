@file:Suppress("TestFunctionName")

package com.noctuai.reportingservice.integrationtest.util

import io.restassured.common.mapper.TypeRef
import io.restassured.response.ExtractableResponse

inline fun <reified T> ExtractableResponse<*>.typedBody(): T = `as`(object : TypeRef<T>() {})
