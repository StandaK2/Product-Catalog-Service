package com.albert.catalog.common.exception

import java.util.concurrent.ConcurrentHashMap

abstract class ErrorReasonTypes {
    private val reasons: MutableMap<String, ErrorReason> = ConcurrentHashMap()

    fun add(reason: ErrorReason) {
        reasons[reason.toString()] = reason
    }

    fun valueOf(name: String): ErrorReason? = reasons[name]
}
