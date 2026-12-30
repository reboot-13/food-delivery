package com.example.fooddeliveryandroid.domain.useCase

import java.math.BigDecimal

internal fun BigDecimal.formatPrice(): String = "${stripTrailingZeros().toPlainString()} ₽"
