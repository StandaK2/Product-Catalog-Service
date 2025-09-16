package com.albert.catalog

import com.albert.catalog.common.config.SecurityConfig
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

    init {
        body()
    }
}
