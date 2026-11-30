package com.noctuai.reportingservice.configuration

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.databind.json.JsonMapper
import com.fasterxml.jackson.module.kotlin.jacksonMapperBuilder
import com.noctuai.reportingservice.configuration.properties.NctStandaloneApiProperties
import generated.com.noctuai.reportingservice.client.nctstandalone.api.StreamApi
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.codec.json.Jackson2JsonDecoder
import org.springframework.http.codec.json.Jackson2JsonEncoder
import org.springframework.web.reactive.function.client.WebClient

typealias NctStandaloneStreamsApi = StreamApi

@Configuration
class ConsumedApiConfiguration(
    private val nctStandaloneApiProperties: NctStandaloneApiProperties
) {

    @Bean
    fun nctStandaloneStreamsApi(): NctStandaloneStreamsApi {
        val nctStandaloneObjectMapper = buildNctStandaloneObjectMapper()
        val webClient = buildNctStandaloneWebClient(nctStandaloneObjectMapper)
        return NctStandaloneStreamsApi(webClient)
    }

    private fun buildNctStandaloneWebClient(nctStandaloneObjectMapper: JsonMapper) = WebClient.builder()
        .baseUrl(nctStandaloneApiProperties.basePath)
        .codecs {
            it.defaultCodecs().jackson2JsonDecoder(Jackson2JsonDecoder(nctStandaloneObjectMapper))
            it.defaultCodecs().jackson2JsonEncoder(Jackson2JsonEncoder(nctStandaloneObjectMapper))
        }
        .defaultHeader(nctStandaloneApiProperties.apiKey.header, nctStandaloneApiProperties.apiKey.value)
        .build()

    private fun buildNctStandaloneObjectMapper(): JsonMapper = jacksonMapperBuilder()
        .findAndAddModules()
        .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
        .build()
}
