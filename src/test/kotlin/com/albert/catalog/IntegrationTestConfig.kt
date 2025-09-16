package com.albert.catalog

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration
class IntegrationTestConfig {
    @Bean
    fun testDataHelper(): IntegrationTestDataHelper {
        return IntegrationTestDataHelper()
    }
}
