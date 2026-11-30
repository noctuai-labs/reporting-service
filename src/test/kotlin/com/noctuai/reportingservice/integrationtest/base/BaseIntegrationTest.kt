package com.noctuai.reportingservice.integrationtest.base

import com.noctuai.reportingservice.integrationtest.setup.FullIntegrationSetup
import com.noctuai.reportingservice.integrationtest.setup.TestSetup
import com.noctuai.reportingservice.integrationtest.starter.PostgreSQLStarter
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.kafka.test.context.EmbeddedKafka
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.ActiveProfiles

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Import(FullIntegrationSetup::class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@EmbeddedKafka(bootstrapServersProperty = "application.kafka.bootstrap-servers")
abstract class BaseIntegrationTest(private val testSetup: TestSetup) : PostgreSQLStarter {
    @BeforeEach
    fun beforeEach() {
        testSetup.beforeEach()
    }

    @AfterEach
    fun afterEach() {
        testSetup.afterEach()
    }

    @BeforeAll
    fun beforeAll() {
        testSetup.beforeAll()
    }

    @AfterAll
    fun afterAll() {
        testSetup.afterAll()
    }
}
