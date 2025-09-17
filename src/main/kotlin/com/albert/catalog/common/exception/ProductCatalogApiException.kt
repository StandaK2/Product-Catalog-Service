package com.albert.catalog.common.exception

abstract class ProductCatalogApiException(
    errorType: ErrorType,
    messageModifier: ((String) -> String)? = null
) : RuntimeException() {

    val errorCode: String = errorType.code
    override val message: String = errorType.message?.let {
        messageModifier?.invoke(it) ?: it
    } ?: "Product Catalog API Error"
}
