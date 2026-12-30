package com.example.romanermilov.food_delivery_backend.exception

class CantCancelOrderException: RuntimeException("Cant cancel order, its already in progress") {
}