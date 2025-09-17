package com.albert.catalog.product.model// Can be a nested class or in its own file
import com.albert.catalog.product.constant.HealthyCategory
import com.albert.catalog.product.constant.UnitType
import com.albert.catalog.product.constant.toHealthyCategory
import com.albert.catalog.product.entity.Product
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyOrder
import java.util.*

@JsonPropertyOrder("uuid", "gold_id", "long_name", "short_name", "iow_unit_type", "healthy_category")
data class ProductCsvRecord(
    @JsonProperty("uuid") val uuid: String,
    @JsonProperty("gold_id") val goldId: String,
    @JsonProperty("long_name") val longName: String,
    @JsonProperty("short_name") val shortName: String,
    @JsonProperty("iow_unit_type") val unitType: String,
    @JsonProperty("healthy_category") val healthyCategory: String
) {

    fun toProduct(): Product {
        val uuid = runCatching { UUID.fromString(uuid) }
            .getOrElse { throw IllegalArgumentException("Invalid UUID format: '${uuid}'") }

        require(goldId.isNotBlank()) { "product id: ${uuid}, gold_id cannot be empty" }
        require(longName.isNotBlank()) { "product id: ${uuid}, long_name cannot be empty" }
        require(shortName.isNotBlank()) { "product id: ${uuid}, short_name cannot be empty" }
        require(longName.length <= 500) { "product id: ${uuid}, long_name exceeds maximum length of 500 characters" }

        val unitType = runCatching { UnitType.valueOf(unitType.uppercase()) }
            .getOrElse {
                throw IllegalArgumentException("Invalid unit type: ${unitType}.")
            }

        val healthyCategory = runCatching { healthyCategory.toHealthyCategory() }
            .getOrElse {
                throw IllegalArgumentException("Invalid healthy category: ${healthyCategory}.")
            }

        return Product(
            id = uuid,
            goldId = goldId,
            longName = longName,
            shortName = shortName,
            unitType = unitType,
            healthyCategory = healthyCategory
        )
    }
}