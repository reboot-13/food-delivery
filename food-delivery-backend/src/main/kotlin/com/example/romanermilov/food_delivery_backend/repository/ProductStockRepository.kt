package com.example.romanermilov.food_delivery_backend.repository

import com.example.romanermilov.food_delivery_backend.entity.ProductStockEntity
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import java.util.Optional

interface ProductStockRepository :
    JpaRepository<ProductStockEntity, Long> {

    fun findAllByPickupPointId(
        pickupPointId: Long
    ): List<ProductStockEntity>

    fun findByPickupPointIdAndProductId(
        pickupPointId: Long,
        productId: Long
    ): Optional<ProductStockEntity>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT stock
        FROM ProductStockEntity stock
        WHERE stock.pickupPoint.id = :pickupPointId
        AND stock.product.id IN :productIds
        ORDER BY stock.product.id
    """)
    fun findAllForUpdate(
        pickupPointId: Long,
        productIds: Collection<Long>
    ): List<ProductStockEntity>
}