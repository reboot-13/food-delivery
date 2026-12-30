package com.example.romanermilov.food_delivery_backend.dto.error

import com.fasterxml.jackson.annotation.JsonInclude

data class ErrorResponse (
    val status: Int,
    val error: String,
    val message: String,
    val timestamp: String,
    @get:JsonInclude(JsonInclude.Include.NON_NULL)
    val code: String? = null
)
