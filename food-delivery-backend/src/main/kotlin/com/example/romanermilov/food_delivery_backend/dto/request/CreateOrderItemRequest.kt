package com.example.romanermilov.food_delivery_backend.dto.request

import jakarta.validation.constraints.Positive


data class CreateOrderItemRequest (
    val productId: Long,
    @field:Positive
    val quantity: Int
)