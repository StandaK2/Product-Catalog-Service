package com.albert.catalog.product.controller

import com.albert.catalog.ControllerTest
import com.albert.catalog.addAcceptHeader
import com.albert.catalog.addBasicAuthHeader
import com.albert.catalog.addJsonContent
import com.albert.catalog.common.constant.ApiVersion
import com.albert.catalog.createMockCsvFile
import com.albert.catalog.jsonContent
import com.albert.catalog.product.constant.HealthyCategory
import com.albert.catalog.product.constant.UnitType
import com.albert.catalog.product.controller.dto.ImportProductsResponse
import com.albert.catalog.product.entity.Product
import io.mockk.every
import io.mockk.just
import io.mockk.runs
import io.mockk.verify
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.multipart
import org.springframework.test.web.servlet.put
import java.util.*

@WebMvcTest(ProductController::class)
class ProductControllerTest : ControllerTest({

    "should correctly access get products EP with pagination" {
        val product1 = Product(
            id = UUID.fromString("efa91293-858c-42e7-a9b4-783632637482"),
            goldId = "12345678",
            longName = "Test Product 1 Long Name",
            shortName = "Test Product 1",
            unitType = UnitType.PIECE,
            healthyCategory = HealthyCategory.BREAD,
        )
        val product2 = Product(
            id = UUID.fromString("bfa91293-858c-42e7-a9b4-783632637483"),
            goldId = "87654321",
            longName = "Test Product 2 Long Name",
            shortName = "Test Product 2",
            unitType = UnitType.KILOGRAM,
            healthyCategory = HealthyCategory.FRUITS_AND_VEGETABLES,
        )
        
        val products = listOf(product1, product2)
        val pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"))
        val page = PageImpl(products, pageable, 2)

        every { productFinderService.findAll(any()) } returns page

        mockMvc.get("/api/v1/products") {
            addAcceptHeader(ApiVersion.VERSION_1_JSON)
            addBasicAuthHeader("testuser", "testpass")
        }.andExpect {
            status { isOk() }
            jsonContent(
                """
                {
                    "content": [
                        {
                            "id": "efa91293-858c-42e7-a9b4-783632637482",
                            "goldId": "12345678",
                            "longName": "Test Product 1 Long Name",
                            "shortName": "Test Product 1",
                            "unitType": "PIECE",
                            "healthyCategory": "BREAD"
                        },
                        {
                            "id": "bfa91293-858c-42e7-a9b4-783632637483",
                            "goldId": "87654321",
                            "longName": "Test Product 2 Long Name",
                            "shortName": "Test Product 2",
                            "unitType": "KILOGRAM",
                            "healthyCategory": "FRUITS_AND_VEGETABLES"
                        }
                    ],
                    "page": 0,
                    "size": 20,
                    "totalElements": 2,
                    "totalPages": 1,
                    "first": true,
                    "last": true,
                    "numberOfElements": 2
                }
                """.trimIndent(),
            )
        }

        verify {
            productFinderService.findAll(any())
        }
    }

    "should correctly access get product EP" {
        val productId = UUID.fromString("efa91293-858c-42e7-a9b4-783632637482")
        val product = Product(
            id = productId,
            goldId = "12345678",
            longName = "Test Product Long Name",
            shortName = "Test Product",
            unitType = UnitType.PIECE,
            healthyCategory = HealthyCategory.BREAD,
        )

        every { productFinderService.getById(productId) } returns product

        mockMvc.get("/api/v1/products/{id}", productId) {
            addAcceptHeader(ApiVersion.VERSION_1_JSON)
            addBasicAuthHeader("testuser", "testpass")
        }.andExpect {
            status { isOk() }
            jsonContent(
                """
                {
                    "id": "efa91293-858c-42e7-a9b4-783632637482",
                    "goldId": "12345678",
                    "longName": "Test Product Long Name",
                    "shortName": "Test Product",
                    "unitType": "PIECE",
                    "healthyCategory": "BREAD"
                }
                """.trimIndent(),
            )
        }

        verify {
            productFinderService.getById(productId)
        }
    }

    "should correctly access update product EP" {
        val productId = UUID.fromString("efa91293-858c-42e7-a9b4-783632637482")
        val updatedProduct = Product(
            id = productId,
            goldId = "87654321",
            longName = "Updated Product Long Name",
            shortName = "Updated Product",
            unitType = UnitType.KILOGRAM,
            healthyCategory = HealthyCategory.FRUITS_AND_VEGETABLES,
        )

        every { productService.updateProduct(any(), any()) } returns updatedProduct

        val requestBody = """
            {
                "goldId": "87654321",
                "longName": "Updated Product Long Name",
                "shortName": "Updated Product",
                "unitType": "KILOGRAM",
                "healthyCategory": "FRUITS_AND_VEGETABLES"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/products/{id}", productId) {
            addAcceptHeader(ApiVersion.VERSION_1_JSON)
            addBasicAuthHeader("testuser", "testpass")
            addJsonContent(requestBody)
        }.andExpect {
            status { isOk() }
            jsonContent(
                """
                {
                    "id": "efa91293-858c-42e7-a9b4-783632637482",
                    "goldId": "87654321",
                    "longName": "Updated Product Long Name",
                    "shortName": "Updated Product",
                    "unitType": "KILOGRAM",
                    "healthyCategory": "FRUITS_AND_VEGETABLES"
                }
                """.trimIndent(),
            )
        }

        verify {
            productService.updateProduct(productId, any())
        }
    }

    "should correctly access delete product EP" {
        val productId = UUID.fromString("efa91293-858c-42e7-a9b4-783632637482")

        every { productService.deleteProduct(productId) } just runs

        mockMvc.delete("/api/v1/products/{id}", productId) {
            addBasicAuthHeader("testuser", "testpass")
        }.andExpect {
            status { isNoContent() }
        }

        verify {
            productService.deleteProduct(productId)
        }
    }

    "should correctly access CSV import EP with valid file" {
        val csvContent = """
            goldId,longName,shortName,unitType,healthyCategory
            12345678,Test Product Long Name,Test Product,PIECE,BREAD
            87654321,Another Product Long Name,Another Product,KILOGRAM,FRUITS_AND_VEGETABLES
        """.trimIndent()
        
        val mockFile = createMockCsvFile("products.csv", csvContent)
        val expectedResponse = ImportProductsResponse(importedCount = 2)

        every { productImportService.importProductsFromCsv(any()) } returns expectedResponse

        mockMvc.multipart("/api/v1/products/import") {
            file(mockFile)
            addAcceptHeader(ApiVersion.VERSION_1_JSON)
            addBasicAuthHeader("testuser", "testpass")
        }.andExpect {
            status { isCreated() }
            jsonContent(
                """
                {
                    "importedCount": 2
                }
                """.trimIndent()
            )
        }

        verify {
            productImportService.importProductsFromCsv(any())
        }
    }
})
