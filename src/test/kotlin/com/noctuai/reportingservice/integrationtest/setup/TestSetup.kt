package com.noctuai.reportingservice.integrationtest.setup

interface TestSetup {
    fun beforeEach() = Unit

    fun afterEach() = Unit

    fun beforeAll() = Unit

    fun afterAll() = Unit
}
