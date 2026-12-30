package com.example.fooddeliveryandroid.data.repository

import com.example.fooddeliveryandroid.data.local.datastore.UserSession
import com.example.fooddeliveryandroid.domain.model.enums.OrderType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExecutingPointRepository @Inject constructor(
    private val checkoutPreferencesRepository: CheckoutPreferencesRepository,
    private val userSession: UserSession
) {
    val executingPointId: Flow<Long?> = combine(
        userSession.currentUser,
        checkoutPreferencesRepository.selectedAddressId,
        checkoutPreferencesRepository.selectedPickupPointId,
        checkoutPreferencesRepository.orderType
    ) { user, addressId, pickupPointId, orderType  ->
        if (user == null) return@combine null

        when(orderType) {
            OrderType.PICKUP -> return@combine pickupPointId
            OrderType.DELIVERY -> {
                val addresses = user.addresses
                addresses.firstOrNull { it.id == addressId }?.executingPointId
            }
        }
    }.distinctUntilChanged()
}