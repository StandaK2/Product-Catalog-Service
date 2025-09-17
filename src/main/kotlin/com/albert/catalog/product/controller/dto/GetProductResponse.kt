package com.albert.catalog.product.controller.dto

import com.albert.catalog.product.entity.Product
import java.util.UUID

data class GetProductResponse(
    val id: UUID,
    val goldId: String,
    val longName: String,
    val shortName: String,
    val unitType: String,
    val healthyCategory: String,
)

fun Product.toGetProductResponse(): GetProductResponse {
    return GetProductResponse(
        id = this.id,
        goldId = this.goldId,
        longName = this.longName,
        shortName = this.shortName,
        unitType = this.unitType.name,
        healthyCategory = this.healthyCategory.name,
    )
}
