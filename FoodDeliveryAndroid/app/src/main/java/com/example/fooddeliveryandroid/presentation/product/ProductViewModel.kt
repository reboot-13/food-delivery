package com.example.fooddeliveryandroid.presentation.product

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddeliveryandroid.data.local.datastore.UserSession
import com.example.fooddeliveryandroid.data.remote.dto.request.AddCartItemRequest
import com.example.fooddeliveryandroid.data.remote.network.NetworkResult
import com.example.fooddeliveryandroid.data.repository.CartRepository
import com.example.fooddeliveryandroid.data.repository.CatalogRepository
import com.example.fooddeliveryandroid.data.repository.CheckoutPreferencesRepository
import com.example.fooddeliveryandroid.data.repository.PickupPointRepository
import com.example.fooddeliveryandroid.domain.model.Address
import com.example.fooddeliveryandroid.domain.model.CatalogProduct
import com.example.fooddeliveryandroid.domain.model.PickupPoint
import com.example.fooddeliveryandroid.domain.model.enums.OrderType
import com.example.fooddeliveryandroid.domain.useCase.QuantityUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val userSession: UserSession,
    private val catalogRepository: CatalogRepository,
    private val checkoutPreferencesRepository: CheckoutPreferencesRepository,
    private val cartRepository: CartRepository,
    private val pickupPointRepository: PickupPointRepository,
    private val quantityUpdater: QuantityUpdater
): ViewModel() {

    private val currentUser = userSession.currentUser
    private val productId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val product: StateFlow<CatalogProduct?> = productId
        .filterNotNull()
        .flatMapLatest { productId ->
            catalogRepository
                .observeCartItemById(productId)
                .map { (product, quantity) ->
                    CatalogProduct(product, quantity)
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )


    val selectedAddress:  StateFlow<Address?> =
        combine(
            currentUser,
            checkoutPreferencesRepository.selectedAddressId
        ) { user, selectedAddressId ->
            user?.addresses?.firstOrNull { address ->
                address.id == selectedAddressId
            }
        } .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            initialValue = null
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedPickupPoint: StateFlow<PickupPoint?> =
        checkoutPreferencesRepository.selectedPickupPointId
            .mapLatest { pickupPointId ->
                if (pickupPointId == null) null
                else {

                    when (val result = pickupPointRepository.getPickupPoint(pickupPointId)) {
                        is NetworkResult.Success -> result.data
                        is NetworkResult.Error -> null
                    }

                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = null
            )


    val orderType: StateFlow<OrderType?> =
        checkoutPreferencesRepository
            .orderType
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                null
            )


    private val _events = MutableSharedFlow<ProductEvent> ()
    val events = _events.asSharedFlow()

    fun loadProduct(productId: Long) {
        this.productId.value = productId
    }

    fun updateQuantity(productId: Long, quantity: Int) {
        viewModelScope.launch {
            val updateResult = quantityUpdater.updateQuantity(productId, quantity)
            if (updateResult is NetworkResult.Error) {
                //Показать ошибку
            }
        }
    }

    fun addProductToCart(productId: Long) {
        if (userSession.currentUser.value == null) {
            viewModelScope.launch {
                _events.emit(ProductEvent.ShowAuthSnackBar)
            }
            return
        }

        Log.d("address", "${orderType.value}, pickuppoint:  ${selectedPickupPoint.value}, selectedAddtess: ${selectedAddress.value}")
        when (orderType.value) {

            OrderType.DELIVERY -> {
                if (selectedAddress.value == null){
                    viewModelScope.launch {
                        _events.emit(ProductEvent.ShowChooseAddressSnackBar)
                    }
                    return
                }
            }

            OrderType.PICKUP ->
                if (selectedPickupPoint.value == null){
                    viewModelScope.launch {
                        _events.emit(ProductEvent.ShowChooseAddressSnackBar)
                    }
                    return
                }
            else -> {
                viewModelScope.launch {
                    _events.emit(ProductEvent.ShowChooseAddressSnackBar)
                }
                return
            }
        }


        viewModelScope.launch {
            val request = AddCartItemRequest(productId)
            when (val result = cartRepository.addCartItem(request)) {
                is NetworkResult.Success -> {
                }

                is NetworkResult.Error -> {
                    // показать ошибку
                }
            }
        }
    }
}