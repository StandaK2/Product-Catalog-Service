package com.albert.catalog.product.exception

import com.albert.catalog.common.exception.ProductCatalogApiException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.BAD_REQUEST)
class CsvImportException(
    errorDetail: String? = null,
) : ProductCatalogApiException(
    errorType = ProductErrorType.PRODUCT_IMPORT_ERROR,
    messageModifier = { (it + errorDetail) },
)

