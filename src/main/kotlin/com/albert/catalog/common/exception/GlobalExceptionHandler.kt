package com.albert.catalog.common.exception

import org.springframework.core.annotation.AnnotatedElementUtils
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.Instant

@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(ProductCatalogApiException::class)
    fun handleApi(e: ProductCatalogApiException): ResponseEntity<ErrorResponse> {
        val status =
            AnnotatedElementUtils.findMergedAnnotation(e.javaClass, ResponseStatus::class.java)
                ?.code
                ?: HttpStatus.BAD_REQUEST

        val errorResponse =
            ErrorResponse(
                timestamp = Instant.now(),
                status = status.value(),
                error = e.reason.errorCode.value,
                message = e.message,
            )
        return ResponseEntity(errorResponse, status)
    }
}

data class ErrorResponse(
    val timestamp: Instant,
    val status: Int,
    val error: String,
    val message: String,
)
