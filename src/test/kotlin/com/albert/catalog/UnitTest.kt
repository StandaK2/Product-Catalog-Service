package com.albert.catalog

import io.kotest.core.spec.style.FreeSpec

abstract class UnitTest(body: UnitTest.() -> Unit = {}) : FreeSpec() {
    init {
        body()
    }
}
