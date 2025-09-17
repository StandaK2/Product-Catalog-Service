package com.albert.catalog.product.controller.dto

import com.albert.catalog.product.entity.Product
import java.util.UUID

data class UpdateProductResponse(
    val id: UUID,
    val goldId: String,
    val longName: String,
    val shortName: String,
    val unitType: String,
    val healthyCategory: String,
)

fun Product.toUpdateProductResponse(): UpdateProductResponse {
    return UpdateProductResponse(
        id = id,
        goldId = goldId,
        longName = longName,
        shortName = shortName,
        unitType = unitType.name,
        healthyCategory = healthyCategory.name,
    )
}
