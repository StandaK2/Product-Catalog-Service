package com.albert.catalog.product.service

import com.albert.catalog.IntegrationTest
import com.albert.catalog.product.constant.HealthyCategory
import com.albert.catalog.product.constant.UnitType
import com.albert.catalog.product.repository.ProductRepository
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort

class ProductFinderServiceIT(
    private val productFinderService: ProductFinderService,
    private val productRepository: ProductRepository,
) : IntegrationTest({

    "should return paginated products with sorting by longName ascending" {
        // Given
        productRepository.count() shouldBe 0
        
        val product1 = testDataHelper.getProduct(
            goldId = "11111111",
            longName = "Zebra Product",
            shortName = "Zebra",
            unitType = UnitType.PIECE,
            healthyCategory = HealthyCategory.OTHER,
        )
        val product2 = testDataHelper.getProduct(
            goldId = "22222222",
            longName = "Apple Product",
            shortName = "Apple",
            unitType = UnitType.PIECE,
            healthyCategory = HealthyCategory.OTHER,
        )
        val product3 = testDataHelper.getProduct(
            goldId = "33333333",
            longName = "Banana Product",
            shortName = "Banana",
            unitType = UnitType.PIECE,
            healthyCategory = HealthyCategory.OTHER,
        )
        
        productRepository.count() shouldBe 3

        // When
        val pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "longName"))
        val result = productFinderService.findAll(pageable)

        // Then
        result.totalElements shouldBe 3
        result.totalPages shouldBe 1
        result.numberOfElements shouldBe 3
        result.content shouldHaveSize 3
        
        // Verify sorting order
        result.content[0].longName shouldBe "Apple Product"
        result.content[1].longName shouldBe "Banana Product"
        result.content[2].longName shouldBe "Zebra Product"
    }
})
