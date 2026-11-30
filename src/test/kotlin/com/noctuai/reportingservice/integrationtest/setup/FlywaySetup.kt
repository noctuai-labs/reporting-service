package com.noctuai.reportingservice.integrationtest.setup

import io.github.oshai.kotlinlogging.KotlinLogging
import org.flywaydb.core.Flyway
import org.springframework.boot.test.context.TestConfiguration

@TestConfiguration
class FlywaySetup(private val flyway: Flyway) : TestSetup {
    private val log = KotlinLogging.logger { }

    override fun afterEach() {
        log.info { "Resetting DB state using Flyway migration as @AfterEach callback" }
        flyway.clean()
        flyway.migrate()
        log.info { "After clearing DB state using Flyway setup" }
    }
}
