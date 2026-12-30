package com.example.romanermilov.food_delivery_backend.service

import com.example.romanermilov.food_delivery_backend.entity.AddressEntity
import com.example.romanermilov.food_delivery_backend.entity.PickupPointEntity
import com.example.romanermilov.food_delivery_backend.exception.DeliveryUnavailableException
import com.example.romanermilov.food_delivery_backend.exception.PickupPointNotFoundException
import com.example.romanermilov.food_delivery_backend.repository.PickupPointRepository
import org.springframework.stereotype.Service
import kotlin.math.*


@Service
class ExecutingPointService (
    private val pickupPointRepository: PickupPointRepository
) {
    companion object {
        private const val DELIVERY_RADIUS_KM = 10.0
        private const val EARTH_RADIUS_KM = 6371.0
    }

    fun findExecutingPointForDelivery (
        latitude: Double,
        longitude: Double,
        activePoints: List<PickupPointEntity>): PickupPointEntity? {

        val nearestPointWithDistance =
            activePoints
            .map { point ->
                point to calculateDistance(
                    latitude1 = latitude,
                    longitude1 = longitude,
                    latitude2 = point.latitude.toDouble(),
                    longitude2 = point.longitude.toDouble()
                )
            }
            .minWithOrNull (
                compareBy<Pair<PickupPointEntity, Double>> {
                    it.second
                }.thenBy { it.first.id }
            )



        val nearestPoint =
            nearestPointWithDistance
                ?.takeIf { it.second <= DELIVERY_RADIUS_KM  }
                ?.first

        return nearestPoint

    }

    fun getExecutingPointForDelivery(
        latitude: Double,
        longitude: Double
    ): PickupPointEntity {

        val activePoints  = pickupPointRepository.findAllByActiveTrueOrderByTitleAsc()

        val nearestPoint = findExecutingPointForDelivery(
            latitude = latitude,
            longitude = longitude,
            activePoints = activePoints
        ) ?: throw DeliveryUnavailableException()

        return nearestPoint
    }

    fun getExecutingPointForPickup(
        pickupPointId: Long
    ): PickupPointEntity  {
        val pickupPoint = pickupPointRepository
            .findByIdAndActiveTrue(pickupPointId)
            .orElseThrow{PickupPointNotFoundException (pickupPointId)}
        return pickupPoint
    }

    private fun calculateDistance(
        latitude1: Double,
        longitude1: Double,
        latitude2: Double,
        longitude2: Double
    ): Double {

        val lat1 = Math.toRadians(latitude1)
        val lat2 = Math.toRadians(latitude2)

        val deltaLat = Math.toRadians(latitude2 - latitude1)
        val deltaLon = Math.toRadians(longitude2 - longitude1)

        val a = sin(deltaLat / 2).pow(2) +
                cos(lat1) * cos(lat2) *
                sin(deltaLon / 2).pow(2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_KM * c
    }
}