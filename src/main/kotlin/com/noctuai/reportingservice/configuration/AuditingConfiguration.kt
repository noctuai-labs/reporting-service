package com.noctuai.reportingservice.configuration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.auditing.DateTimeProvider
import org.springframework.data.jpa.repository.config.EnableJpaAuditing
import java.time.OffsetDateTime
import java.util.Optional

private const val DATE_TIME_PROVIDER = "offsetDateTimeProvider"

@Configuration
@EnableJpaAuditing(dateTimeProviderRef = DATE_TIME_PROVIDER)
class AuditingConfiguration {

    @Bean(DATE_TIME_PROVIDER)
    fun dateTimeProvider() = DateTimeProvider { Optional.of(OffsetDateTime.now()) }
}
