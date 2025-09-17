package com.albert.catalog.product.repository

import com.albert.catalog.common.domain.BaseRepository
import com.albert.catalog.product.entity.Product
import org.springframework.stereotype.Repository

@Repository
interface ProductRepository : BaseRepository<Product> {
}
