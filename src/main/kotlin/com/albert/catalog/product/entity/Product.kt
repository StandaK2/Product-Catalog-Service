package com.albert.catalog.product.entity

import com.albert.catalog.common.domain.DeletableEntity
import com.albert.catalog.product.constant.HealthyCategory
import com.albert.catalog.product.constant.UnitType
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.util.UUID

@Entity
@Table(name = "product")
@JsonIgnoreProperties("createdAt", "updatedAt", "deletedAt")
class Product(
    id: UUID? = null,

    @Column(name = "gold_id", nullable = false)
    var goldId: String,

    @Column(name = "long_name", nullable = false, length = 500)
    var longName: String,

    @Column(name = "short_name", nullable = false)
    var shortName: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "unit_type", nullable = false)
    var unitType: UnitType,

    @Enumerated(EnumType.STRING)
    @Column(name = "healthy_category", nullable = false)
    var healthyCategory: HealthyCategory,
) : DeletableEntity() {

    @Id
    @Column(updatable = false)
    override val id: UUID = id ?: UUID.randomUUID()

    @Version
    @Column(name = "version")
    private var version: Long = 0
}
