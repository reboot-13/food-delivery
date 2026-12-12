package com.example.romanermilov.food_delivery_backend.exception

class InsufficientStockException(
    val productId: Long,
    val productName: String,
    val requestedQuantity: Int,
    val availableQuantity: Int
) : RuntimeException(
    "Insufficient stock for product '$productName'. " +
            "Requested: $requestedQuantity, " +
            "available: $availableQuantity"
)