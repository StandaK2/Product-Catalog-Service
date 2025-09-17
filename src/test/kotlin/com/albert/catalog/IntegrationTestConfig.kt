package com.albert.catalog

import com.albert.catalog.product.repository.ProductRepository
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration
class IntegrationTestConfig {
    @Bean
    fun testDataHelper(productRepository: ProductRepository): IntegrationTestDataHelper {
        return IntegrationTestDataHelper(productRepository)
    }
}
