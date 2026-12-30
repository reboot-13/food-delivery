package com.example.fooddeliveryandroid.data.remote.network.api

import com.example.fooddeliveryandroid.data.remote.dto.response.ProductResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductApi {
    @GET("products")
    suspend fun getProducts(
        @Query("executingPointId") executingPointId: Long? = null
    ): List<ProductResponse>

    @GET("products/{id}")
    suspend fun getProductById(
        @Path("id") productId: Long,
        @Query("executingPointId") executingPointId: Long? = null
    ) : ProductResponse
}