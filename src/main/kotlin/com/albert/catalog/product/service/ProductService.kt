package com.albert.catalog.product.service

import com.albert.catalog.product.controller.dto.UpdateProductRequest
import com.albert.catalog.product.entity.Product
import com.albert.catalog.product.repository.ProductRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val productFinderService: ProductFinderService,
) {
    
    @Transactional
    fun updateProduct(id: UUID, request: UpdateProductRequest): Product {
        val existingProduct = productFinderService.getById(id)
        
        existingProduct.apply {
            goldId = request.goldId
            longName = request.longName
            shortName = request.shortName
            unitType = request.unitType
            healthyCategory = request.healthyCategory
        }
        
        return productRepository.save(existingProduct)
    }
    
    @Transactional
    fun deleteProduct(id: UUID) {
        val existingProduct = productFinderService.getById(id)
        existingProduct.markDeleted()
        productRepository.save(existingProduct)
    }
}