package com.albert.catalog.product.service

import com.albert.catalog.common.exception.ProductCatalogApiException
import com.albert.catalog.common.service.BaseFinderService
import com.albert.catalog.product.entity.Product
import com.albert.catalog.product.exception.ProductNotFoundException
import com.albert.catalog.product.repository.ProductRepository
import org.springframework.http.HttpStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.ResponseStatus

@Service
@Transactional(readOnly = true)
class ProductFinderService(
    productRepository: ProductRepository,
) : BaseFinderService<Product, ProductRepository>(
        repository = productRepository,
        notFoundException = { ProductNotFoundException() },
    ) {
    
    fun findAll(pageable: Pageable): Page<Product> {
        return repository.findAll(pageable)
    }
}