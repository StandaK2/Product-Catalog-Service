package com.albert.catalog.common.service

import com.albert.catalog.common.domain.BaseRepository
import com.albert.catalog.common.domain.Entity
import com.albert.catalog.common.exception.ProductCatalogApiException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

abstract class BaseFinderService<E : Entity, R : BaseRepository<E>>(
    protected val repository: R,
    protected val notFoundException: () -> ProductCatalogApiException,
) {
    @Transactional(readOnly = true)
    open fun existsById(id: UUID): Boolean = repository.existsById(id)

    @Transactional(readOnly = true)
    open fun findById(id: UUID): E? = repository.findByIdOrNull(id)

    @Transactional(readOnly = true)
    open fun getById(id: UUID): E = repository.findByIdOrNull(id) ?: throw notFoundException()

    @Transactional(readOnly = true)
    open fun findAll(): List<E> = repository.findAll()

    @Transactional(readOnly = true)
    open fun findAllByIdIn(ids: Set<UUID>): List<E> {
        if (ids.isEmpty()) return listOf()
        return repository.findAllByIdIn(ids)
    }

    @Transactional(readOnly = true)
    open fun findAllByIdNotIn(ids: Set<UUID>): List<E> {
        if (ids.isEmpty()) return repository.findAll()
        return repository.findAllByIdNotIn(ids)
    }

    @Transactional(readOnly = true)
    open fun validateIfExists(id: UUID) {
        if (!repository.existsById(id)) throw notFoundException()
    }

    @Transactional(readOnly = true)
    open fun validateIfAllExist(ids: Set<UUID>) {
        if (ids.isEmpty()) return
        if (repository.countAllByIdIn(ids) != ids.size.toLong()) throw notFoundException()
    }
}
