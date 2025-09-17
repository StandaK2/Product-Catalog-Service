package com.albert.catalog

import com.albert.catalog.common.config.SecurityConfig
import com.albert.catalog.product.service.ProductFinderService
import com.albert.catalog.product.service.ProductImportService
import com.albert.catalog.product.service.ProductService
import com.ninjasquad.springmockk.MockkBean
import io.kotest.core.spec.style.FreeSpec
import io.kotest.extensions.spring.SpringExtension
import io.mockk.junit5.MockKExtension
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc

@ActiveProfiles("test")
@ExtendWith(MockKExtension::class)
@Import(SecurityConfig::class)
abstract class ControllerTest(body: ControllerTest.() -> Unit = {}) : FreeSpec() {
    override fun extensions() = listOf(SpringExtension)

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var productFinderService: ProductFinderService

    @MockkBean
    lateinit var productService: ProductService

    @MockkBean
    lateinit var productImportService: ProductImportService

    init {
        body()
    }
}
