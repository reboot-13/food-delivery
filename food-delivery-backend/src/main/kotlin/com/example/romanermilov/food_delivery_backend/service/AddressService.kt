package com.example.romanermilov.food_delivery_backend.service

import com.example.romanermilov.food_delivery_backend.dto.request.CreateAddressRequest
import com.example.romanermilov.food_delivery_backend.dto.request.UpdateAddressRequest
import com.example.romanermilov.food_delivery_backend.dto.response.AddressResponse
import com.example.romanermilov.food_delivery_backend.entity.AddressEntity
import com.example.romanermilov.food_delivery_backend.entity.UserEntity
import com.example.romanermilov.food_delivery_backend.exception.IncorrectAuthData
import com.example.romanermilov.food_delivery_backend.exception.AddressNotFoundException
import com.example.romanermilov.food_delivery_backend.mapper.AddressMapper
import com.example.romanermilov.food_delivery_backend.repository.AddressRepository
import com.example.romanermilov.food_delivery_backend.repository.PickupPointRepository
import org.apache.tomcat.jni.Buffer.address
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service

@Service
class AddressService(
    private val addressRepository: AddressRepository,
    private val executingPointService: ExecutingPointService,
    private val pickupPointRepository: PickupPointRepository
) {

    private fun getExecutingPointId(address: AddressEntity): Long {
        return executingPointService.getExecutingPointForDelivery(
            latitude = address.latitude.toDouble(),
            longitude = address.longitude.toDouble()
        ).id!!
    }


    fun isDeliveryAvailable(latitude: Double, longitude: Double): Boolean =
        executingPointService.findExecutingPointForDelivery(
            latitude = latitude,
            longitude = longitude,
            activePoints = pickupPointRepository.findAllByActiveTrueOrderByTitleAsc()
        ) != null

    fun getUserAddresses(): List<AddressResponse> {
        val user = getUser()
        val addresses = addressRepository.findAllByUserId(requireNotNull(user.id))

        if (addresses.isEmpty()) return emptyList()

        val activePoints = pickupPointRepository
            .findAllByActiveTrueOrderByTitleAsc()

        return addresses.map { address ->
            val executingPoint = executingPointService
                .findExecutingPointForDelivery(
                    latitude = address.latitude.toDouble(),
                    longitude = address.longitude.toDouble(),
                    activePoints = activePoints
                )
            AddressMapper.toResponse(
                address = address,
                executingPointId = executingPoint?.id
            )
        }
    }

    fun getAddress(addressId: Long): AddressResponse {
        val user = getUser()
        val address = findUserAddress(user, addressId)

        val activePoints = pickupPointRepository
            .findAllByActiveTrueOrderByTitleAsc()

        val executingPoint = executingPointService.findExecutingPointForDelivery(
            latitude = address.latitude.toDouble(),
            longitude = address.longitude.toDouble(),
            activePoints = activePoints
        )

        return AddressMapper.toResponse(
            address = address,
            executingPointId = executingPoint?.id)
    }

    fun createAddress(
        request: CreateAddressRequest
    ): AddressResponse {
        val user = getUser()

        val address = AddressEntity(
            user = user,
            title = request.title,
            city = request.city,
            street = request.street,
            house = request.house,
            apartment = request.apartment,
            entrance = request.entrance,
            floor = request.floor,
            intercom = request.intercom,
            comment = request.comment,
            latitude = request.latitude,
            longitude = request.longitude
        )

        val executingPointId = getExecutingPointId(address)

        val savedAddress = addressRepository.save(address)

        return AddressMapper.toResponse(
            savedAddress,
            executingPointId = executingPointId)
    }

    fun updateAddress(
        addressId: Long,
        request: UpdateAddressRequest
    ): AddressResponse {
        val user = getUser()
        val address = findUserAddress(user, addressId)

        val updatedAddress = AddressEntity(
            id = address.id,
            user = address.user,
            title = request.title,
            city = request.city,
            street = request.street,
            house = request.house,
            apartment = request.apartment,
            entrance = request.entrance,
            floor = request.floor,
            intercom = request.intercom,
            comment = request.comment,
            latitude = request.latitude,
            longitude = request.longitude
        )

        val executingPointId = getExecutingPointId(updatedAddress)

        val savedAddress = addressRepository.save(updatedAddress)

        return AddressMapper.toResponse(
            address = savedAddress,
            executingPointId = executingPointId)
    }

    fun deleteAddress(addressId: Long) {
        val user = getUser()
        val address = findUserAddress(user, addressId)

        addressRepository.delete(address)
    }

    private fun findUserAddress(
        user: UserEntity,
        addressId: Long
    ): AddressEntity {
        return addressRepository
            .findByIdAndUserId(
                addressId = addressId,
                userId = requireNotNull(user.id)
            )
            .orElseThrow {
                AddressNotFoundException(addressId)
            }
    }

    private fun getUser(): UserEntity {
        val authentication = SecurityContextHolder
            .getContext()
            .authentication

        return authentication?.principal as? UserEntity
            ?: throw IncorrectAuthData()
    }

}
