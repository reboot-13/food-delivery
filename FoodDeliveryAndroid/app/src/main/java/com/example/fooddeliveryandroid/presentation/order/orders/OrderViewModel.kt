package com.example.fooddeliveryandroid.presentation.order.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddeliveryandroid.data.remote.network.NetworkResult
import com.example.fooddeliveryandroid.data.repository.OrderRepository
import com.example.fooddeliveryandroid.domain.model.Order
import com.example.fooddeliveryandroid.domain.model.enums.OrderStatus
import com.example.fooddeliveryandroid.presentation.order.OrderCancellation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
): ViewModel() {
    private val cancellation = OrderCancellation(orderRepository)
    val cancelStates = cancellation.states

    val uiState = flow<OrderUIState> {
        var orders = when (val result = orderRepository.getOrders()) {
            is NetworkResult.Success -> result.data
            is NetworkResult.Error -> {
                emit(OrderUIState.Error("Не удалось загрузить заказы"))
                return@flow
            }
        }

        emit(OrderUIState.Success(orders))
        orders.filter { it.status != OrderStatus.COMPLETED && it.status != OrderStatus.CANCELLED }
            .map { orderRepository.observeOrder(it.id, alreadyLoaded = true) }
            .merge()
            .collect { updated ->
                if (orders.firstOrNull { it.id == updated.id } == updated) return@collect
                orders = orders.map { if (it.id == updated.id) updated else it }
                emit(OrderUIState.Success(orders))
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrderUIState.Loading)

    fun cancelOrder(order: Order) {
        val current = (uiState.value as? OrderUIState.Success)?.orders
            ?.firstOrNull { it.id == order.id } ?: return
        viewModelScope.launch {
            cancellation.cancel(current)
        }
    }
}
