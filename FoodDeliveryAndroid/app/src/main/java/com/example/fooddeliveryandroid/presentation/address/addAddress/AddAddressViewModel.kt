package com.example.fooddeliveryandroid.presentation.address.addAddress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddeliveryandroid.data.remote.network.NetworkResult
import com.example.fooddeliveryandroid.data.repository.AddressRepository
import com.example.fooddeliveryandroid.domain.geocoder.YandexGeocoder
import com.example.fooddeliveryandroid.domain.model.AddressMapSelection
import com.example.fooddeliveryandroid.presentation.address.DeliveryIssue
import com.example.fooddeliveryandroid.presentation.address.deliveryIssue
import com.yandex.mapkit.geometry.Point
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddAddressViewModel @Inject constructor(
    private val reverseGeocoder: YandexGeocoder,
    private val addressRepository: AddressRepository,
): ViewModel() {

    private val _uiState = MutableStateFlow(AddAddressUIState())
    val uiState = _uiState.asStateFlow()

    private var geocodingJob: Job? = null
    private var lastZoom = AddressMapDefaults.ZOOM

    fun onMapCenterChanged(
        latitude: Double,
        longitude: Double,
        zoom: Float
    ) {
        geocodingJob?.cancel()
        lastZoom = zoom
        val point = AddressMapSelection(latitude, longitude)
        _uiState.value = AddAddressUIState(selection = point, isGeocoding = true)

        geocodingJob = viewModelScope.launch {
            delay(400)

            val availability = async {
                addressRepository.isDeliveryAvailable(latitude, longitude)
            }
            val selection = try {
                val result = reverseGeocoder.reverseGeocode(
                    point = Point(latitude, longitude),
                    zoom = zoom
                )
                point.copy(
                    formattedAddress = result.formattedAddress,
                    city = result.city,
                    street = result.street,
                    house = result.house
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                point
            }

            val result = availability.await()
            ensureActive()
            _uiState.value = mapSelectionState(selection, result)
        }
    }

    fun retry() {
        val selection = uiState.value.selection
        onMapCenterChanged(selection.latitude, selection.longitude, lastZoom)
    }

    override fun onCleared() {
        reverseGeocoder.cancelCurrentRequest()
        geocodingJob = null
        super.onCleared()
    }
}

internal fun mapSelectionState(
    selection: AddressMapSelection,
    availability: NetworkResult<Boolean>
): AddAddressUIState {
    val issue = availability.deliveryIssue()
    val error = when {
        issue != null -> issue.message
        selection.formattedAddress.isNullOrBlank() -> "Не удалось определить адрес. Введите его вручную"
        else -> null
    }
    return AddAddressUIState(
        selection = selection,
        error = error,
        canRetry = issue == DeliveryIssue.CHECK_FAILED
    )
}
