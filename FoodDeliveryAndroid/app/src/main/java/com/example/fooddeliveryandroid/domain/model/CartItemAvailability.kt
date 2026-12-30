package com.example.fooddeliveryandroid.domain.model

sealed interface CartItemAvailability {
    data object Available: CartItemAvailability

    data object Unavailable: CartItemAvailability

    data class InsufficientStock(
        val availableStocks: Int
    ): CartItemAvailability

    data object Unknown: CartItemAvailability
}