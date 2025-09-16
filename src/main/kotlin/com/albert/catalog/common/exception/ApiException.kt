package com.albert.catalog.common.exception

abstract class ApiException(
    val source: Source,
    val reason: ErrorReason,
    override val message: String,
    val shouldBeLogged: Boolean = true,
) : RuntimeException(message)
