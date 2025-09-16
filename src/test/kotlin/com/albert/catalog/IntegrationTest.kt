package com.albert.catalog

import io.kotest.core.spec.style.FreeSpec
import io.kotest.core.test.TestCase
import io.kotest.core.test.TestResult
import io.kotest.core.test.isRootTest
import io.kotest.extensions.spring.SpringExtension
import io.mockk.clearAllMocks
import io.mockk.confirmVerified
import io.mockk.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(classes = [IntegrationTestConfig::class, ContainerTestConfiguration::class])
abstract class IntegrationTest(
    body: IntegrationTest.() -> Unit = {},
    private val cleanAfterEachWithDataTestCase: Boolean = true,
) : FreeSpec() {
    override fun extensions() = listOf(SpringExtension)

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    lateinit var testDataHelper: IntegrationTestDataHelper

    init {
        body()
    }

    override suspend fun beforeAny(testCase: TestCase) {
        super.beforeAny(testCase)
        // Set up any default mock behaviors here
        // In the product catalog project, we don't have external services to mock yet
    }

    override suspend fun afterAny(
        testCase: TestCase,
        result: TestResult,
    ) {
        super.afterAny(testCase, result)
        if (cleanAfterEachWithDataTestCase || testCase.isRootTest()) {
            jdbcTemplate.execute(TRUNCATE_ALL_TABLES_SQL)
            verifyAndClearMocks()
        }
    }

    private fun verifyAndClearMocks() {
        // In the product catalog project, we don't have mocks to verify yet
        // This method is here for consistency with the reference project
        // When you add mocks, add verification logic here
        try {
            // confirmVerified() calls will go here when you add mocked dependencies
        } finally {
            clearAllMocks()
        }
    }
}

private const val TRUNCATE_ALL_TABLES_SQL = """
	DO
	$$ DECLARE r RECORD;
	BEGIN
		FOR r IN (SELECT tablename FROM pg_tables WHERE schemaname = current_schema()) LOOP
			IF r.tablename <> 'flyway_schema_history' THEN
				EXECUTE 'TRUNCATE TABLE ' || quote_ident(r.tablename) || ' RESTART IDENTITY CASCADE';
			END IF;
		END LOOP;
	END $$;
"""
