package com.albert.catalog.product.exception

import com.albert.catalog.common.exception.ErrorType

enum class ProductErrorType(
    override val code: String,
    override val message: String? = null,
) : ErrorType {
    PRODUCT_NOT_FOUND("100", "Product not found."),
    PRODUCT_IMPORT_ERROR("101", "Processing product import failed.")
}
