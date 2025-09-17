package com.albert.catalog.product.controller.dto

import com.albert.catalog.product.entity.Product
import org.springframework.data.domain.Page

data class GetProductsResponse(
    val content: List<GetProductResponse>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val first: Boolean,
    val last: Boolean,
    val numberOfElements: Int,
)

fun Page<Product>.toGetProductsResponse(): GetProductsResponse {
    return GetProductsResponse(
        content = this.content.map { it.toGetProductResponse() },
        page = this.number,
        size = this.size,
        totalElements = this.totalElements,
        totalPages = this.totalPages,
        first = this.isFirst,
        last = this.isLast,
        numberOfElements = this.numberOfElements,
    )
}
