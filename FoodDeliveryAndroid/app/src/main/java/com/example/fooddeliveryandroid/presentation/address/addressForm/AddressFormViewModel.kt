package com.example.fooddeliveryandroid.presentation.address.addressForm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddeliveryandroid.data.local.datastore.UserSession
import com.example.fooddeliveryandroid.data.remote.dto.request.CreateAddressRequest
import com.example.fooddeliveryandroid.data.remote.dto.request.UpdateAddressRequest
import com.example.fooddeliveryandroid.data.remote.network.NetworkResult
import com.example.fooddeliveryandroid.data.repository.AddressRepository
import com.example.fooddeliveryandroid.data.repository.CheckoutPreferencesRepository
import com.example.fooddeliveryandroid.domain.geocoder.YandexGeocoder
import com.example.fooddeliveryandroid.domain.model.AddressMapSelection
import com.example.fooddeliveryandroid.domain.model.DeliveryCities
import com.example.fooddeliveryandroid.domain.model.DeliveryCity
import com.example.fooddeliveryandroid.domain.useCase.buildAddressText
import com.example.fooddeliveryandroid.presentation.address.DeliveryIssue
import com.example.fooddeliveryandroid.presentation.address.deliveryIssue
import com.example.fooddeliveryandroid.presentation.address.isDeliveryUnavailable
import com.yandex.mapkit.search.SuggestItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class AddressFormViewModel @Inject constructor(
    private val addressRepository: AddressRepository,
    private val checkoutPreferencesRepository: CheckoutPreferencesRepository,
    private val geocoder: YandexGeocoder,
    private val userSession: UserSession
): ViewModel() {
    private val _uiState = MutableStateFlow(AddressFormUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<AddressFormEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var isInitialized = false
    private var editingAddressId: Long? = null
    private var suggestingJob: Job? = null
    private var resolvingJob: Job? = null

    fun initialize(selection: AddressMapSelection?,
                   addressId: Long?) {
        if (isInitialized) return
        isInitialized = true

        editingAddressId = addressId

        resolvingJob = viewModelScope.launch {
            if (addressId != null) {
                loadAddress(addressId)
            } else {
                selection?.let (::initializeFromMap)
            }
        }
    }

    fun onAddressQueryChanged(query: String) {
        suggestingJob?.cancel()
        resolvingJob?.cancel()

        _uiState.update { state ->
            state.copy(
                addressQuery = query,
                mapSelection = null,
                isResolvingSuggestion = false,
                deliveryIssue = null,
                street = "",
                house = "",
                isSuggestionsExpanded = query.trim().length >= 3,
                suggestedAddresses = emptyList(),
                formError = null
            )
        }

        val normalizedQuery = query.trim()
        if (normalizedQuery.length < 3) {
            _uiState.update {
                it.copy(
                    isSuggestionsExpanded = false,
                )
            }
            return
        }

        val city = DeliveryCities.values()
            .firstOrNull { it.name == _uiState.value.city }
            ?: run {
                _uiState.update {
                    it.copy(
                        isSuggestionsExpanded = false,
                    )
                }
                return
            }

        suggestingJob = viewModelScope.launch {
            delay(200)
            try {
                val suggestions = geocoder.geoSuggest(
                    query = normalizedQuery,
                    city = city,
                )

                _uiState.update { state ->
                    state.copy(
                        suggestedAddresses = suggestions .take(6),
                        isSuggestionsExpanded = suggestions.isNotEmpty(),
                        formError = null
                    )
                }
            } catch (e: CancellationException){
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        suggestedAddresses = emptyList(),
                        isSuggestionsExpanded = false,
                        formError = "Ничего не нашли :("
                    )
                }
            }
        }
    }

    private suspend fun onResolvedAddressSelected(
        selection: AddressMapSelection
    ) {
        _uiState.update { state ->
            state.copy(
                mapSelection = selection,
                city = selection.city ?: state.city,
                street = selection.street.orEmpty(),
                house = selection.house.orEmpty(),
                addressQuery = listOfNotNull(
                    selection.street,
                    selection.house
                )
                    .filter { it.isNotBlank() }
                    .joinToString(", ")
                    .ifBlank { selection.formattedAddress.orEmpty() },
                suggestedAddresses = emptyList(),
                isSuggestionsExpanded = false,
                isResolvingSuggestion = true,
                deliveryIssue = null,
                formError = null
            )
        }
        val result = addressRepository.isDeliveryAvailable(selection.latitude, selection.longitude)
        currentCoroutineContext().ensureActive()
        _uiState.update { state ->
            state.copy(isResolvingSuggestion = false, deliveryIssue = result.deliveryIssue())
        }
    }

    fun retryDeliveryCheck() {
        val state = _uiState.value
        if (state.deliveryIssue != DeliveryIssue.CHECK_FAILED) return
        val selection = state.mapSelection ?: return
        resolvingJob = viewModelScope.launch { onResolvedAddressSelected(selection) }
    }

    fun clearAddressSuggestions() {
        suggestingJob?.cancel()
        _uiState.update {
            it.copy(
                suggestedAddresses = emptyList(),
                isSuggestionsExpanded = false
            )
        }
    }

    fun onSuggestionSelected(item: SuggestItem) {
        when (item.action) {
            SuggestItem.Action.SUBSTITUTE -> {
                // Подставляем текст и автоматически
                // запускаем следующий запрос Geosuggest.
                onAddressQueryChanged(item.displayText ?: item.title.text)
            }

            SuggestItem.Action.SEARCH -> {
                resolveSelectedSuggestion(item)
            }

            SuggestItem.Action.FOLLOW_LINK -> {
                // В форме адреса внешние ссылки не используем.
                clearAddressSuggestions()
            }
        }
    }

    private fun resolveSelectedSuggestion(item: SuggestItem) {
        suggestingJob?.cancel()
        resolvingJob?.cancel()

        val city = DeliveryCities.values()
            .firstOrNull { it.name == _uiState.value.city }
            ?: return

        _uiState.update {
            it.copy(
                suggestedAddresses = emptyList(),
                isSuggestionsExpanded = false,
                isResolvingSuggestion = true,
                mapSelection = null,
                deliveryIssue = null,
                formError = null
            )
        }

        resolvingJob = viewModelScope.launch {
            val selection = try {
                geocoder.resolveSuggestion(
                    item = item,
                    city = city
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSuggestionsExpanded = false,
                        isResolvingSuggestion = false,
                        formError = "Не удалось определить координаты адреса"
                    )
                }
                return@launch
            }
            ensureActive()
            onResolvedAddressSelected(selection)
        }
    }

    fun createAddress() {
        val state = _uiState.value
        if (!validateAddress()) return

        val selection = state.mapSelection ?: return


        val request = CreateAddressRequest(
        title = state.title.trim().takeIf { it.isNotEmpty() },
        city = state.city.trim(),
        street = state.street.trim(),
        house = state.house.trim(),
        apartment = state.apartment.trim().takeIf { it.isNotEmpty() },
        entrance = state.entrance.trim().takeIf { it.isNotEmpty() },
        floor = state.floor.trim().takeIf { it.isNotEmpty() }?.toShortOrNull(),
        intercom = state.intercom.trim().takeIf { it.isNotEmpty() },
        comment = state.comment.trim().takeIf { it.isNotEmpty() },
        latitude = BigDecimal.valueOf(selection.latitude),
        longitude = BigDecimal.valueOf(selection.longitude)
    )

    viewModelScope.launch {
        _uiState.update { state ->
            state.copy(
                isSaving = true,
                formError = null
            )
        }
        try {
            when (val result = addressRepository.createAddress(request)) {
                is NetworkResult.Success -> {
                    val address = result.data
                    userSession.addAddress(address)
                    checkoutPreferencesRepository.setSelectedAddressId(address.id)
                    _events.send(
                        AddressFormEvent.AddressSaved(address)
                    )

                }
                is NetworkResult.Error -> {
                    onSaveFailed(result, selection)
                }
            }
        } finally {
            _uiState.update { it.copy ( isSaving = false) }
            }
        }
    }

    fun updateAddress() {
        val addressId = editingAddressId ?: return
        if (!_uiState.value.canSave) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, formError = null)
            }

            val state = _uiState.value

            val selection = state.mapSelection

            if (selection == null) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        formError = "Не удалось определить координаты адреса"
                    )
                }
                return@launch
            }

            val request = UpdateAddressRequest(
                title = state.title.ifBlank { null },
                city = state.city,
                street = state.street,
                house = state.house,
                apartment = state.apartment.ifBlank { null },
                entrance = state.entrance.ifBlank { null },
                floor = state.floor.toShortOrNull(),
                intercom = state.intercom.ifBlank { null },
                comment = state.comment.ifBlank { null },
                latitude = selection.latitude.toBigDecimal(),
                longitude = selection.longitude.toBigDecimal()
            )

            when (val result = addressRepository.updateAddress(addressId, request)) {
                is NetworkResult.Success -> {
                    val updatedAddress = result.data

                    userSession.updateAddress(updatedAddress)

                    _uiState.update {
                        it.copy(isSaving = false)
                    }

                    _events.send(AddressFormEvent.AddressSaved(updatedAddress))
                }

                is NetworkResult.Error -> {
                    onSaveFailed(result, selection)
                }
            }
        }
    }

    private fun onSaveFailed(result: NetworkResult.Error, selection: AddressMapSelection) {
        _uiState.update { state ->
            when {
                state.mapSelection != selection -> state.copy(isSaving = false)
                result.isDeliveryUnavailable -> state.copy(isSaving = false, deliveryIssue = DeliveryIssue.UNAVAILABLE)
                else -> state.copy(
                    isSaving = false,
                    formError = if (result.code == 400) "Проверьте введённые данные" else "Не удалось сохранить адрес"
                )
            }
        }
    }

    private fun validateAddress(): Boolean {
        val state = _uiState.value

        if (!state.canSave) return false

        val error = when {
            state.city.isBlank() -> {
                "Выберите город"
            }

            DeliveryCities.values().none {
                it.name == state.city
            } -> {
                "В этом городе пока не доставляем :("
            }

            state.addressQuery.isBlank() -> {
                "Укажите улицу и дом"
            }

            state.street.isBlank() -> {
                "Выберите улицу и дом из подсказок"
            }

            state.house.isBlank() -> {
                "Выберите конкретный дом из подсказок"
            }

            state.mapSelection == null -> {
                "Выберите полный адрес из подсказок"
            }

            state.floor.isNotBlank() &&
                    state.floor.toShortOrNull() == null -> {
                "Этаж должен быть целым числом"
            }

            else -> null
        }

        _uiState.update {
            it.copy(formError = error)
        }

        return error == null
    }

    fun onTitleChanged(value: String) {
        updateForm { copy(title = value) }
    }

    fun onCitySelected(city: DeliveryCity) {
        suggestingJob?.cancel()
        resolvingJob?.cancel()

        _uiState.update { state ->
            state.copy(
                city = city.name,
                addressQuery = "",
                street = "",
                house = "",
                entrance = "",
                mapSelection = null,
                suggestedAddresses = emptyList(),
                isSuggestionsExpanded = false,
                isResolvingSuggestion = false,
                deliveryIssue = null,
                formError = null
            )
        }
    }

    fun onApartmentChanged(value: String) {
        updateForm { copy(apartment = value) }
    }

    fun onEntranceChanged(value: String) {
        updateForm { copy(entrance = value) }
    }

    fun onFloorChanged(value: String) {
        updateForm { copy(floor = value) }
    }

    fun onIntercomChanged(value: String) {
        updateForm { copy(intercom = value) }
    }

    fun onCommentChanged(value: String) {
        updateForm { copy(comment = value) }
    }

    private fun updateForm(update: AddressFormUiState.() -> AddressFormUiState) {
        _uiState.update {state ->
            state.update().copy(formError = null)
        }
    }

    private suspend fun loadAddress(addressId: Long) {
        _uiState.update {
            it.copy(
                formError = null
            )
        }

        when (val result = addressRepository.getAddress(addressId)) {
            is NetworkResult.Success -> {
                val address = result.data

                _uiState.update {
                    it.copy(
                        city = address.city,
                        street = address.street,
                        house = address.house,
                        apartment = address.apartment.orEmpty(),
                        entrance = address.entrance.orEmpty(),
                        floor = address.floor?.toString() ?: "",
                        intercom = address.intercom.orEmpty(),
                        comment = address.comment.orEmpty(),
                        title = address.title.orEmpty(),
                        addressQuery = buildAddressText(address),
                        mapSelection = AddressMapSelection(
                            latitude = address.latitude.toDouble(),
                            longitude = address.longitude.toDouble()
                        )
                    )
                }
            }

            is NetworkResult.Error -> {
                _uiState.update {
                    it.copy(
                        formError = result.exception.message
                    )
                }
            }
        }
    }

    private fun initializeFromMap(selection: AddressMapSelection?) {
        _uiState.update { state ->
            if (selection == null) state
            else{
                val addressText = listOfNotNull(selection.street, selection.house)
                    .map {
                        it.trim()
                    }
                    .filter { it.isNotEmpty() }
                    .joinToString(", ")

                val availableCity = DeliveryCities.values()
                    .firstOrNull{ it.name == selection.city }
                    ?.name

                state.copy(
                    mapSelection = selection,
                    addressQuery = addressText.ifBlank {
                        selection.formattedAddress.orEmpty()
                    },
                    suggestedAddresses = emptyList(),
                    title = state.title.ifBlank {
                        state.title
                    },
                    city = availableCity ?: state.city,
                    street = selection.street.orEmpty(),
                    house = selection.house.orEmpty(),
                    formError = null
                )
            }
        }
    }
}

