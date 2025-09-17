package com.albert.catalog.common.exception

import jakarta.validation.ConstraintViolation
import jakarta.validation.ConstraintViolationException
import org.springframework.core.annotation.AnnotationUtils
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.orm.ObjectOptimisticLockingFailureException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import java.time.Instant
import java.util.stream.Collectors

@ControllerAdvice
class GlobalExceptionHandler {
    
    @ExceptionHandler(ProductCatalogApiException::class)
    fun handleApiException(ex: ProductCatalogApiException): ResponseEntity<ErrorResponse> {
        val status = AnnotationUtils.findAnnotation(ex.javaClass, ResponseStatus::class.java)
                ?.code
                ?: HttpStatus.INTERNAL_SERVER_ERROR

        return handleException(
            message = ex.message ?: "An error occurred",
            status = status,
            code = ex.errorCode
        )
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintException(ex: ConstraintViolationException): ResponseEntity<ErrorResponse> {
        val message = ex.constraintViolations.stream()
            .map { v: ConstraintViolation<*> -> v.propertyPath.toString() + " " + v.message }
            .collect(Collectors.joining("; "))
        return handleException(message, HttpStatus.BAD_REQUEST, "VALIDATION_ERROR")
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException::class)
    fun handleOptimisticLockingFailure(ex: ObjectOptimisticLockingFailureException): ResponseEntity<ErrorResponse> {
        return handleException(
            message = "The resource was modified by another user. Please refresh and try again.",
            status = HttpStatus.CONFLICT,
            code = "CONCURRENT_MODIFICATION"
        )
    }
    
    @ExceptionHandler(Exception::class)
    fun handleOther(ex: Exception): ResponseEntity<ErrorResponse> {
        return handleException(
            message = ex.message ?: "An unexpected error occurred",
            status = HttpStatus.INTERNAL_SERVER_ERROR,
            code = "INTERNAL_ERROR"
        )
    }
    
    private fun handleException(
        message: String,
        status: HttpStatus,
        code: String = "GENERIC_ERROR"
    ): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            timestamp = Instant.now(),
            status = status.value(),
            message = message,
            code = code
        )
        return ResponseEntity(errorResponse, HttpHeaders(), status)
    }
}
data class ErrorResponse(
    val timestamp: Instant,
    val status: Int,
    val message: String,
    val code: String,
)
