package com.albert.catalog.product.service

import com.albert.catalog.IntegrationTest
import com.albert.catalog.product.constant.HealthyCategory
import com.albert.catalog.product.constant.UnitType
import com.albert.catalog.product.controller.dto.UpdateProductRequest
import com.albert.catalog.product.repository.ProductRepository
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class ProductServiceIT(
    private val productService: ProductService,
    private val productRepository: ProductRepository,
) : IntegrationTest({

        "should correctly update product" {
            val existingProduct = testDataHelper.getProduct(
                goldId = "87654321",
                longName = "Original Product Name",
                shortName = "Original",
                unitType = UnitType.KILOGRAM,
                healthyCategory = HealthyCategory.FRUITS_AND_VEGETABLES,
            )
            productRepository.count() shouldBe 1

            val updateRequest = UpdateProductRequest(
                goldId = "12345678",
                longName = "Updated Product Long Name",
                shortName = "Updated Product",
                unitType = UnitType.LITER,
                healthyCategory = HealthyCategory.BREAD,
            )

            val result = productService.updateProduct(existingProduct.id, updateRequest)

            productRepository.count() shouldBe 1
            result.let {
                it.id shouldBe existingProduct.id
                it.goldId shouldBe "12345678"
                it.longName shouldBe "Updated Product Long Name"
                it.shortName shouldBe "Updated Product"
                it.unitType shouldBe UnitType.LITER
                it.healthyCategory shouldBe HealthyCategory.BREAD
            }

            val savedProduct = productRepository.findById(existingProduct.id).orElse(null)
            savedProduct.shouldNotBeNull()
            savedProduct.let {
                it.goldId shouldBe "12345678"
                it.longName shouldBe "Updated Product Long Name"
                it.shortName shouldBe "Updated Product"
                it.unitType shouldBe UnitType.LITER
                it.healthyCategory shouldBe HealthyCategory.BREAD
            }
        }

        "should correctly delete product by marking it as deleted" {
            val existingProduct = testDataHelper.getProduct(
                goldId = "99999999",
                longName = "Product to Delete",
                shortName = "Delete Me",
                unitType = UnitType.GRAM,
                healthyCategory = HealthyCategory.RED_MEAT_AND_FISH,
            )
            productRepository.count() shouldBe 1
            existingProduct.isDeleted() shouldBe false

            productService.deleteProduct(existingProduct.id)

            productRepository.count() shouldBe 1
            val savedProduct = productRepository.findById(existingProduct.id).orElse(null)
            savedProduct.shouldNotBeNull()
            savedProduct.isDeleted() shouldBe true
        }
    })
