package com.example.romanermilov.food_delivery_backend.service

import com.example.romanermilov.food_delivery_backend.dto.response.ProductResponse
import com.example.romanermilov.food_delivery_backend.exception.PickupPointNotFoundException
import com.example.romanermilov.food_delivery_backend.exception.ProductNotFoundException
import com.example.romanermilov.food_delivery_backend.mapper.ProductMapper
import com.example.romanermilov.food_delivery_backend.repository.PickupPointRepository
import com.example.romanermilov.food_delivery_backend.repository.ProductRepository
import com.example.romanermilov.food_delivery_backend.repository.ProductStockRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service

@Service
class ProductService (
    private val productRepository: ProductRepository,
    private val pickupPointRepository: PickupPointRepository,
    private val stockRepository: ProductStockRepository
){
    @Transactional
    fun getAllProducts(
        executingPointId: Long?,
    ): List<ProductResponse>{
        val products = productRepository.findAll()

        if (executingPointId == null) {
            return products.map(ProductMapper::toResponse)
        }
        validateExecutingPoint(pickupPointId = executingPointId)

        val stocks = stockRepository
            .findAllByPickupPointId(executingPointId)
            .associate { stockEntity ->
                stockEntity.product.id to stockEntity.quantity
            }
        val productsWithStocks = products.map { product ->
            ProductMapper.toResponse(
                product = product,
                stockQuantity = stocks[product.id] ?: 0
            )
        }

        return productsWithStocks
    }

    @Transactional
    fun getProductById(
        id: Long,
        executingPointId: Long?): ProductResponse {
        val product = productRepository
            .findById(id)
            .orElseThrow { ProductNotFoundException(id) }

        if (executingPointId == null) {
            return product.let(ProductMapper::toResponse)
        }
        validateExecutingPoint(executingPointId)

        val stockQuantity = stockRepository
            .findByPickupPointIdAndProductId(pickupPointId = executingPointId, productId = id)
            .map { it.quantity }
            .orElse(0)

        val productWithStocks = ProductMapper.toResponse(
            product = product,
            stockQuantity = stockQuantity
        )

        return productWithStocks
    }

    private fun validateExecutingPoint(pickupPointId: Long) {
        pickupPointRepository
            .findByIdAndActiveTrue(pickupPointId)
            .orElseThrow { PickupPointNotFoundException(pickupPointId) }
    }
}