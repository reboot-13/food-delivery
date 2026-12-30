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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.transformWhile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepository @Inject constructor(
    private val safeApiCall: SafeApiCall,
    private val orderApi: OrderApi
) {
    private val cancellationUpdates = MutableSharedFlow<Order>()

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

    fun observeOrder(orderId: Long, alreadyLoaded: Boolean = false): Flow<Order> {
        val polling = flow {
            if (alreadyLoaded) delay(5_000)
            while (true) {
                when (val result = getOrderById(orderId)) {
                    is NetworkResult.Success -> emit(result.data)
                    is NetworkResult.Error -> if (result.code in listOf(401, 403, 404)) return@flow
                }
                delay(5_000)
            }
        }
        return merge(cancellationUpdates.filter { it.id == orderId }, polling)
            .transformWhile { order ->
                emit(order)
                order.status != OrderStatus.COMPLETED && order.status != OrderStatus.CANCELLED
            }
    }

    suspend fun cancelOrder(orderId: Long): NetworkResult<Order> {
        val result = safeApiCall {
            val response = orderApi.cancelOrder(orderId)
            OrderMapper.responseToModel(response)
        }
        when (result) {
            is NetworkResult.Success -> cancellationUpdates.emit(result.data)
            is NetworkResult.Error -> if (result.code == 409) {
                val latest = getOrderById(orderId)
                if (latest is NetworkResult.Success) cancellationUpdates.emit(latest.data)
            }
        }
        return result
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
