package com.albert.catalog.common.exception

abstract class ProductCatalogApiException(
    reason: ErrorReason,
    message: String,
    shouldBeLogged: Boolean = true,
) : ApiException(
        source = ErrorSource,
        reason = reason,
        message = message,
        shouldBeLogged = shouldBeLogged,
    )

private object ErrorSource : Source {
    override val errorCode: ErrorCode
        get() = ErrorCode("PRODUCT-CATALOG")
}
