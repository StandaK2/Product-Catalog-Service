package com.albert.catalog.product.controller.dto

import com.albert.catalog.product.constant.HealthyCategory
import com.albert.catalog.product.constant.UnitType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class UpdateProductRequest(
    @field:NotBlank
    @field:Size(min = 8, max = 8, message = "Gold ID must be exactly 8 characters")
    val goldId: String,

    @field:NotBlank
    @field:Size(max = 500)
    val longName: String,

    @field:NotBlank
    val shortName: String,
    val unitType: UnitType,
    val healthyCategory: HealthyCategory,
)
