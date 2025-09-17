package com.albert.catalog.product.service

import com.albert.catalog.product.controller.dto.ImportProductsResponse
import com.albert.catalog.product.entity.Product
import com.albert.catalog.product.exception.CsvImportException
import com.albert.catalog.product.model.ProductCsvRecord
import com.albert.catalog.product.repository.ProductRepository
import com.fasterxml.jackson.dataformat.csv.CsvMapper
import com.fasterxml.jackson.dataformat.csv.CsvSchema
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.io.BufferedReader
import java.io.InputStreamReader

@Service
class ProductImportService(
    private val productRepository: ProductRepository,
    private val csvMapper: CsvMapper,
) {

    /**
     * Imports products from a CSV file by streaming and saving in chunks.
     * Throws CsvImportException if any record is invalid or parsing fails.
     */
    @Transactional
    fun importProductsFromCsv(file: MultipartFile): ImportProductsResponse =
        runCatching {
            BufferedReader(InputStreamReader(file.inputStream, Charsets.UTF_8)).use { bufferedReader ->
                val recordIterator = csvMapper
                    .readerFor(ProductCsvRecord::class.java)
                    .with(CsvSchema.emptySchema().withHeader())
                    .readValues<ProductCsvRecord>(bufferedReader)

                val productChunk = mutableListOf<Product>()
                var totalImportedCount = 0

                recordIterator.forEach { record ->
                    productChunk.add(record.toProduct())

                    if (productChunk.size == BATCH_SIZE) {
                        totalImportedCount += processBatch(productChunk)
                        productChunk.clear()
                    }
                }

                if (productChunk.isNotEmpty()) {
                    totalImportedCount += processBatch(productChunk)
                }

                ImportProductsResponse(importedCount = totalImportedCount)
            }
        }.getOrElse { e ->
            throw CsvImportException(errorDetail = e.message ?: "Failed to import CSV.")
        }

    private fun processBatch(csvProducts: List<Product>): Int {
        val productIds = csvProducts.map { it.id }.toSet()
        val existingProductsMap = productRepository.findAllByIdIn(productIds)
            .associateBy { it.id }

        val productsToInsert = mutableListOf<Product>()

        csvProducts.forEach { csvProduct ->
            val existingProduct = existingProductsMap[csvProduct.id]

            if (existingProduct != null) {
                existingProduct.apply {
                    goldId = csvProduct.goldId
                    longName = csvProduct.longName
                    shortName = csvProduct.shortName
                    unitType = csvProduct.unitType
                    healthyCategory = csvProduct.healthyCategory
                }
            } else {
                productsToInsert.add(csvProduct)
            }
        }

        if (productsToInsert.isNotEmpty()) {
            productRepository.saveAll(productsToInsert)
        }

        return csvProducts.size
    }
}

private const val BATCH_SIZE = 1000