package com.albert.catalog.product.controller.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Response for CSV import operation")
data class ImportProductsResponse(
    val importedCount: Int
)

