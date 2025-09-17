package com.albert.catalog.product.controller

import com.albert.catalog.common.constant.ApiVersion
import com.albert.catalog.product.controller.dto.GetProductResponse
import com.albert.catalog.product.controller.dto.GetProductsResponse
import com.albert.catalog.product.controller.dto.ImportProductsResponse
import com.albert.catalog.product.controller.dto.UpdateProductRequest
import com.albert.catalog.product.controller.dto.UpdateProductResponse
import com.albert.catalog.product.controller.dto.toGetProductResponse
import com.albert.catalog.product.controller.dto.toGetProductsResponse
import com.albert.catalog.product.controller.dto.toUpdateProductResponse
import com.albert.catalog.product.service.ProductFinderService
import com.albert.catalog.product.service.ProductImportService
import com.albert.catalog.product.service.ProductService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@Tag(name = "Product")
@RestController
@RequestMapping("/api/v1/products")
class ProductController(
    private val productFinderService: ProductFinderService,
    private val productService: ProductService,
    private val productImportService: ProductImportService,
) {
    @GetMapping(produces = [ApiVersion.VERSION_1_JSON])
    fun getProducts(
        @PageableDefault(size = 10, sort = ["createdAt"], direction = Sort.Direction.DESC) pageable: Pageable
    ): GetProductsResponse = productFinderService.findAll(pageable).toGetProductsResponse()

    @GetMapping("/{id}", produces = [ApiVersion.VERSION_1_JSON])
    fun getProduct(@PathVariable id: UUID): GetProductResponse =
        productFinderService.getById(id).toGetProductResponse()

    @PutMapping("/{id}", produces = [ApiVersion.VERSION_1_JSON])
    fun updateProduct(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateProductRequest
    ): UpdateProductResponse = productService.updateProduct(id, request).toUpdateProductResponse()

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteProduct(@PathVariable id: UUID) = productService.deleteProduct(id)

    @PostMapping("/import", produces = [ApiVersion.VERSION_1_JSON])
    @ResponseStatus(HttpStatus.CREATED)
    fun importProducts(
        @RequestParam("file") file: MultipartFile
    ): ImportProductsResponse = productImportService.importProductsFromCsv(file)
}
