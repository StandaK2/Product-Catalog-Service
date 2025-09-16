package com.albert.catalog.common.exception

object CustomErrorReasonTypes : ErrorReasonTypes() {
    val PRODUCT_NOT_FOUND = ExtendedErrorReasonType.PRODUCT_NOT_FOUND
    val CSV_PROCESSING_ERROR = ExtendedErrorReasonType.CSV_PROCESSING_ERROR
}

enum class ExtendedErrorReasonType : ErrorReason {
    PRODUCT_NOT_FOUND,
    CSV_PROCESSING_ERROR,
    ;

    override val errorCode: ErrorCode
        get() = ErrorCode(this.name)
}
