package com.example.romanermilov.food_delivery_backend.controller

import com.example.romanermilov.food_delivery_backend.dto.response.ProductResponse
import com.example.romanermilov.food_delivery_backend.dto.response.ShortProductResponse
import com.example.romanermilov.food_delivery_backend.service.ProductService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/products")
class ProductController (val productService: ProductService) {
    @GetMapping
    fun getProducts(
        @RequestParam(required = false) executingPointId: Long?,
    ): List<ProductResponse> {
        return productService.getAllProducts(executingPointId = executingPointId)

    }
    @GetMapping("/{productId}")
    fun getProductById(
        @PathVariable productId: Long,
        @RequestParam(required = false) executingPointId: Long?): ProductResponse {
        return productService.getProductById(
            id = productId,
            executingPointId = executingPointId)
    }
}

