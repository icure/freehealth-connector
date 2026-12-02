package org.taktik.freehealth.middleware

import org.springframework.boot.web.servlet.ServletContextInitializer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler
import org.springframework.web.servlet.HandlerExceptionResolver
import org.taktik.freehealth.middleware.sentry.SentryCaptureExceptionResolver


@Configuration
class MiddlewareConfiguration {
    @Bean
    fun threadPoolTaskScheduler() = ThreadPoolTaskScheduler().apply {
        poolSize = 5
        threadNamePrefix = "ThreadPoolTaskScheduler"
    }

    // Replaces io.sentry.spring.SentryExceptionResolver, which duplicated every event and bypassed tags and fingerprints
    @Bean
    fun sentryExceptionResolver(): HandlerExceptionResolver {
        return SentryCaptureExceptionResolver()
    }

    @Bean
    fun sentryServletContextInitializer(): ServletContextInitializer {
        return io.sentry.spring.SentryServletContextInitializer()
    }
}
