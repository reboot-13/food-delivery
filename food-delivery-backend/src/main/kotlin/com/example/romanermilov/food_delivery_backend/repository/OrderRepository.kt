package com.example.romanermilov.food_delivery_backend.repository

import com.example.romanermilov.food_delivery_backend.entity.OrderEntity
import com.example.romanermilov.food_delivery_backend.entity.UserEntity
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock

interface OrderRepository: JpaRepository<OrderEntity, Long> {
    fun findOrdersByUser(user: UserEntity): List<OrderEntity>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findOrderByIdAndUser(id: Long, user: UserEntity): OrderEntity?
}