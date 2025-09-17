package com.albert.catalog

import com.albert.catalog.product.constant.HealthyCategory
import com.albert.catalog.product.constant.UnitType
import com.albert.catalog.product.entity.Product
import com.albert.catalog.product.repository.ProductRepository
import org.springframework.stereotype.Component

@Component
class IntegrationTestDataHelper(
    private val productRepository: ProductRepository,
) {
    
    fun getProduct(
        goldId: String = "12345678",
        longName: String = "Test Product Long Name",
        shortName: String = "Test Product",
        unitType: UnitType = UnitType.PIECE,
        healthyCategory: HealthyCategory = HealthyCategory.OTHER,
    ): Product {
        val product = Product(
            goldId = goldId,
            longName = longName,
            shortName = shortName,
            unitType = unitType,
            healthyCategory = healthyCategory,
        )
        return productRepository.save(product)
    }
}
