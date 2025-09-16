package com.albert.catalog.common.domain

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.NoRepositoryBean
import java.util.UUID

@NoRepositoryBean
interface BaseRepository<E : Entity> : JpaRepository<E, UUID> {
    fun findAllByIdIn(ids: Set<UUID>): List<E>

    fun findAllByIdNotIn(ids: Set<UUID>): List<E>

    fun countAllByIdIn(ids: Set<UUID>): Long
}
