package com.noctuai.reportingservice.client

import com.noctuai.reportingservice.configuration.NctStandaloneStreamsApi
import com.noctuai.reportingservice.mapper.toSimpleStreamData
import com.noctuai.reportingservice.model.common.SimpleStreamData
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.stereotype.Service

@Service
class NctStandaloneClientService(
    private val nctStandaloneStreamsApi: NctStandaloneStreamsApi
) {
    private val logger = KotlinLogging.logger { }

    suspend fun getAllStreams(): List<SimpleStreamData> {
        logger.info { "Querying nct-standalone API for all streams" }
        return nctStandaloneStreamsApi.getStreams()
            .awaitSingle()
            .map { it.toSimpleStreamData() }
    }
}
