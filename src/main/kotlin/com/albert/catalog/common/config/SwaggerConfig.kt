package com.albert.catalog.common.config

import com.fasterxml.jackson.databind.ObjectMapper
import io.swagger.v3.core.jackson.ModelResolver
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.media.StringSchema
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.servers.Server
import org.springdoc.core.customizers.OpenApiCustomizer
import org.springdoc.core.models.GroupedOpenApi
import org.springdoc.core.utils.SpringDocUtils
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
@ConditionalOnProperty(name = ["springdoc.api-docs.enabled"], havingValue = "true", matchIfMissing = true)
class SwaggerConfig(
    @Value("\${albert.catalog.api.base-url}")
    private val serverUrl: String,
) {
    init {
        ModelResolver.enumsAsRef = true
        SpringDocUtils.getConfig().replaceWithSchema(
            Duration::class.java,
            StringSchema().apply {
                format = "duration"
            },
        )
    }

    @Bean
    fun openApiConfiguration(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title("Product Catalog API")
                    .version("1.0.0")
                    .description("Product Catalog Service API Documentation")
                    .contact(
                        Contact()
                            .email("info@albert.com")
                            .name("Albert Development Team"),
                    ),
            )
            .addServersItem(
                Server()
                    .url(serverUrl)
                    .description("Server"),
            )
            .components(
                Components()
                    .addSecuritySchemes(
                        "basicAuth",
                        SecurityScheme()
                            .type(SecurityScheme.Type.HTTP)
                            .scheme("basic")
                            .description("Basic Authentication"),
                    ),
            )
    }

    /**
     * Map custom mapper to support snake/camel case
     *
     * @param objectMapper Project object mapper
     * @return Model resolver
     */
    @Bean
    fun modelResolver(objectMapper: ObjectMapper): ModelResolver {
        return ModelResolver(objectMapper)
    }

    @Bean
    fun nullableCustomizer() =
        OpenApiCustomizer { openAPI ->
            openAPI.components?.schemas?.values?.forEach { schema ->
                if (schema.type == "object" && schema.properties != null) {
                    val requiredProps = schema.required?.toSet() ?: emptySet()
                    schema.properties.forEach { (propName, propSchema) ->
                        // If property is not required, add "null" to its type array
                        if (!requiredProps.contains(propName)) {
                            // Convert single type to type array if needed
                            if (propSchema.type != null && propSchema.types == null) {
                                propSchema.type(null)
                                propSchema.addType(propSchema.type)
                            }

                            // Add "null" to the type array
                            propSchema.addType("null")
                        }
                    }
                }
            }
        }

    @Bean
    fun apiGroup(nullableCustomizer: OpenApiCustomizer): GroupedOpenApi =
        GroupedOpenApi.builder()
            .group("API")
            .pathsToMatch("/api/**")
            .addOpenApiCustomizer(nullableCustomizer)
            .build()
}
