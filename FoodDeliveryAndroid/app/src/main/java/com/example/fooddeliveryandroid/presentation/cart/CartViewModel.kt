package com.example.fooddeliveryandroid.presentation.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddeliveryandroid.data.local.datastore.UserSession
import com.example.fooddeliveryandroid.data.remote.network.NetworkResult
import com.example.fooddeliveryandroid.data.repository.CartRepository
import com.example.fooddeliveryandroid.data.repository.CheckoutPreferencesRepository
import com.example.fooddeliveryandroid.data.repository.OrderRepository
import com.example.fooddeliveryandroid.data.repository.PickupPointRepository
import com.example.fooddeliveryandroid.domain.model.Address
import com.example.fooddeliveryandroid.domain.model.CartItem
import com.example.fooddeliveryandroid.domain.model.Order
import com.example.fooddeliveryandroid.domain.model.PickupPoint
import com.example.fooddeliveryandroid.domain.model.enums.OrderType
import com.example.fooddeliveryandroid.domain.useCase.QuantityUpdater
import com.example.fooddeliveryandroid.presentation.address.DELIVERY_UNAVAILABLE_MESSAGE
import com.example.fooddeliveryandroid.presentation.address.isDeliveryUnavailable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

fun isDeliveryUnavailable(orderType: OrderType, address: Address?): Boolean =
    orderType == OrderType.DELIVERY && address != null && address.executingPointId == null

fun NetworkResult.Error.createOrderMessage(orderType: OrderType): String =
    if (orderType == OrderType.DELIVERY && isDeliveryUnavailable) {
        DELIVERY_UNAVAILABLE_MESSAGE
    } else {
        "Ошибка создания заказа, проверьте подключение к интернету или повторите позже"
    }

private data class OrderFailure(
    val orderType: OrderType,
    val address: Address?,
    val message: String
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CartViewModel @Inject constructor (
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val userSession: UserSession,
    private val checkoutPreferencesRepository: CheckoutPreferencesRepository,
    private val pickupPointRepository: PickupPointRepository,
    private val quantityUpdater: QuantityUpdater
): ViewModel() {

    val uiState: StateFlow<CartUIState> =
        userSession.currentUser
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(CartUIState.Unauthorized)
            } else {
                cartRepository
                    .observeCartItems()
                    .map<List<CartItem>, CartUIState> { cartItems ->
                        CartUIState.Success(cartItems)
                    }
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            initialValue = CartUIState.Loading
        )
    val createdOrderId: StateFlow<Long?> =
        userSession.lastCreatedOrderId
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    val orderType: StateFlow<OrderType> =
        checkoutPreferencesRepository
            .orderType
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                OrderType.DELIVERY
            )

    val selectedAddress: StateFlow<Address?> =
        combine(
            checkoutPreferencesRepository.selectedAddressId,
            userSession.currentUser
        ) { selectedAddressId, user ->
            user?.addresses?.firstOrNull {
                it.id == selectedAddressId
            }

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val selectedPickupPoint: StateFlow<PickupPoint?> =
        checkoutPreferencesRepository.selectedPickupPointId
            .flatMapLatest { selectedPickupPointId ->
                if (selectedPickupPointId == null)
                    flowOf<PickupPoint?>(null)
                else {
                    flow{
                        when (val result = pickupPointRepository.getPickupPoint(selectedPickupPointId)) {
                            is NetworkResult.Success -> {
                                emit(result.data)
                            }
                            is NetworkResult.Error ->{
                                emit(null)
                            }
                        }
                    }
                }
            } .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    val currentOrder: StateFlow<Order?> = userSession
        .lastCreatedOrderId
        .flatMapLatest { orderId ->
            if (orderId == null) {
                flowOf(null)
            } else {
                orderRepository.observeOrder(orderId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val orderFailure = MutableStateFlow<OrderFailure?>(null)
    val createOrderError = combine(orderType, selectedAddress, orderFailure) { type, address, failure ->
        when {
            failure?.orderType == type && failure.address == address -> failure.message
            else -> null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            userSession.currentUser
                .filterNotNull()
                .collect {
                    loadCartItems()
                }
        }
    }

    fun clearCreatedOrder() {
        viewModelScope.launch {
            userSession.clearLastCreatedOrderId()
        }
    }

    private suspend fun loadCartItems(){
        cartRepository.syncCart()
    }

    fun updateCartItemQuantity(productId: Long, quantity: Int) {
        viewModelScope.launch {
            quantityUpdater.updateQuantity(productId, quantity)
        }
    }

    fun createOrder(
        cartItems: List<CartItem>,
    ) {
        viewModelScope.launch {
            orderFailure.value = null

            val orderType =
                checkoutPreferencesRepository.orderType.first()

            val addressId =
                checkoutPreferencesRepository.selectedAddressId.first()

            val pickupPointId =
                checkoutPreferencesRepository.selectedPickupPointId.first()

            val address = userSession.currentUser.value?.addresses?.firstOrNull { it.id == addressId }

            if (!isDestinationValid(
                orderType = orderType,
                addressId = addressId,
                pickupPointId = pickupPointId
            )) {
                orderFailure.value = OrderFailure(
                    orderType, address, "Выберите адрес доставки или пункт самовывоза"
                )
                return@launch
            }

            if (isDeliveryUnavailable(orderType, address)) return@launch

            when (val orderResult = orderRepository.createOrder(
                cartItems = cartItems,
                orderType = orderType,
                addressId = addressId,
                pickupPointId = pickupPointId)) {
                is NetworkResult.Success -> {
                    clearLocalCart()

                    userSession.saveLastCreatedOrderId(
                        orderResult.data.id
                    )
                }
                is NetworkResult.Error -> {
                    orderFailure.value = OrderFailure(
                        orderType, address, orderResult.createOrderMessage(orderType)
                    )
                }
            }
        }
    }

    fun setOrderType(orderType: OrderType) {
        viewModelScope.launch {
            checkoutPreferencesRepository.setOrderType(orderType)
        }
    }

    private suspend fun clearLocalCart() {
        cartRepository.clearLocalCartItems()
    }

    private fun isDestinationValid(
        orderType: OrderType,
        addressId: Long?,
        pickupPointId: Long?
    ): Boolean {
        return when (orderType) {
            OrderType.DELIVERY ->{
                addressId != null
            }

            OrderType.PICKUP ->
                pickupPointId != null

        }
    }
}
