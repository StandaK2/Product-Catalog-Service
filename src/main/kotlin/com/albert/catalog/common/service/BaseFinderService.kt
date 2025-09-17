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
    open fun getById(id: UUID): E = repository.findByIdOrNull(id) ?: throw notFoundException()
}
