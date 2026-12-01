package com.example.fooddeliveryandroid.data.repository

import com.example.fooddeliveryandroid.data.remote.dto.request.CreateOrderRequest
import com.example.fooddeliveryandroid.data.remote.network.NetworkResult
import com.example.fooddeliveryandroid.data.remote.network.SafeApiCall
import com.example.fooddeliveryandroid.data.remote.network.api.OrderApi
import com.example.fooddeliveryandroid.domain.mapper.OrderMapper
import com.example.fooddeliveryandroid.domain.model.CartItem
import com.example.fooddeliveryandroid.domain.model.Order
import com.example.fooddeliveryandroid.domain.model.enums.OrderStatus
import com.example.fooddeliveryandroid.domain.model.enums.OrderType
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import javax.inject.Inject

class OrderRepository @Inject constructor(
    private val safeApiCall: SafeApiCall,
    private val orderApi: OrderApi
) {
    suspend fun getOrders(): NetworkResult<List<Order>> {
        return safeApiCall {
            orderApi.getOrders().map { orderResponse ->
                OrderMapper.responseToModel(orderResponse)
            }.asReversed()
        }
    }


    private suspend fun getOrderById(id: Long): NetworkResult<Order> {
        return safeApiCall {
            val response = orderApi.getOrderById(id)
            OrderMapper.responseToModel(response)
        }
    }

    fun observeOrder(orderId: Long): Flow<Order> {
        return flow {
            while (currentCoroutineContext().isActive) {
                when (val result = getOrderById(orderId)) {
                    is NetworkResult.Error -> return@flow
                    is NetworkResult.Success -> {
                        val order = result.data
                        emit(order)
                        if (
                            order.status == OrderStatus.COMPLETED ||
                            order.status == OrderStatus.CANCELLED
                        ) {
                            return@flow
                        }
                    }
                }
                delay(5_000)
            }
        }
    }

    suspend fun createOrder(
        cartItems: List<CartItem>,
        orderType: OrderType,
        addressId: Long?,
        pickupPointId: Long?
    ): NetworkResult<Order> {
        return safeApiCall {
            val request = CreateOrderRequest(
                items = cartItems.map { cartItem ->
                    OrderMapper.cartItemToOrderItemRequest(cartItem)
               },
                orderType = orderType,
                addressId = when (orderType) {
                    OrderType.DELIVERY -> addressId
                    OrderType.PICKUP -> null
                },
                pickupPointId = when (orderType) {
                    OrderType.DELIVERY -> null
                    OrderType.PICKUP -> pickupPointId
                }
            )
            val response = orderApi.createOrder(request)
            OrderMapper.responseToModel(response)
        }
    }
}