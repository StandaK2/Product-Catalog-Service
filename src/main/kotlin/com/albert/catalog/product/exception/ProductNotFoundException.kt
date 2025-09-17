package com.albert.catalog.product.exception

import com.albert.catalog.common.exception.ProductCatalogApiException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.NOT_FOUND)
class ProductNotFoundException : ProductCatalogApiException(ProductErrorType.PRODUCT_NOT_FOUND)