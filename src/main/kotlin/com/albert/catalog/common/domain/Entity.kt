package com.albert.catalog.common.domain

import jakarta.persistence.Column
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import java.time.Instant
import java.util.UUID

@MappedSuperclass
abstract class IdentityEntity(
    @Id
    @Column(updatable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    open val id: Long = -1,
)

@MappedSuperclass
abstract class Entity(
    @Id
    @Column(updatable = false)
    open val id: UUID = UUID.randomUUID(),
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Entity) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}

@MappedSuperclass
abstract class CreatableEntity : Entity() {
    @Column(updatable = false, nullable = false)
    val createdAt: Instant = Instant.now()

    @PrePersist
    private fun onPersist() {
        doOnPersist()
    }

    protected open fun doOnPersist() {
    }
}

@MappedSuperclass
abstract class UpdatableEntity : CreatableEntity() {
    var updatedAt: Instant = createdAt
        private set

    @PreUpdate
    private fun onUpdate() {
        updatedAt = Instant.now()
        doOnUpdate()
    }

    protected open fun doOnUpdate() {
    }
}

@MappedSuperclass
abstract class DeletableEntity : UpdatableEntity() {
    var deletedAt: Instant? = null
        private set

    fun isDeleted() = deletedAt != null

    fun markDeleted() {
        if (deletedAt == null) deletedAt = Instant.now()
    }

    fun reactivate() {
        deletedAt = null
    }
}
