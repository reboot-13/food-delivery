package com.example.fooddeliveryandroid.data.remote.network.api

import retrofit2.Response
import retrofit2.http.GET

interface ConnectionApi {
    @GET("health")
    suspend fun checkConnection(): Response<Unit>
}