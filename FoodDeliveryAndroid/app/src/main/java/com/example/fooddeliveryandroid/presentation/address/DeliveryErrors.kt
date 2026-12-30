package com.example.fooddeliveryandroid.presentation.address

import com.example.fooddeliveryandroid.data.remote.network.NetworkResult

const val DELIVERY_UNAVAILABLE_MESSAGE = "Сейчас мы не доставляем по этому адресу"

val NetworkResult.Error.isDeliveryUnavailable: Boolean
    get() = code == 400 && apiCode == "DELIVERY_UNAVAILABLE"

enum class DeliveryIssue(val message: String) {
    UNAVAILABLE(DELIVERY_UNAVAILABLE_MESSAGE),
    CHECK_FAILED("Не удалось проверить доступность доставки")
}

fun NetworkResult<Boolean>.deliveryIssue(): DeliveryIssue? = when (this) {
    is NetworkResult.Success -> if (data) null else DeliveryIssue.UNAVAILABLE
    is NetworkResult.Error -> if (isDeliveryUnavailable) DeliveryIssue.UNAVAILABLE else DeliveryIssue.CHECK_FAILED
}
