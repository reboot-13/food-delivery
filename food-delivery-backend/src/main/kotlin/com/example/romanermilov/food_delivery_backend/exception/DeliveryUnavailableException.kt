package com.example.romanermilov.food_delivery_backend.exception

class DeliveryUnavailableException :
    RuntimeException("Delivery is unavailable for this address")