package com.noctuai.reportingservice.configuration.properties

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("application.client.nct-standalone.api")
data class NctStandaloneApiProperties(
    val apiKey: ApiKey,
    val basePath: String
)

data class ApiKey(
    val header: String,
    val value: String
)
