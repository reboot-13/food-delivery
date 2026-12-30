package com.example.fooddeliveryandroid.domain.model

import java.math.BigDecimal

data class CartItem (
    val product: Product,
    val quantity: Int
) {
    val totalPrice: BigDecimal
        get() = product.price * quantity.toBigDecimal()

    val availability: CartItemAvailability
        get() {
            val stocks = product.stockQuantity
            return when {
                !product.available -> CartItemAvailability.Unavailable
                stocks == null -> CartItemAvailability.Unknown
                stocks <= 0 -> CartItemAvailability.Unavailable
                stocks < quantity -> CartItemAvailability.InsufficientStock(stocks)
                else -> CartItemAvailability.Available
            }
        }
}
