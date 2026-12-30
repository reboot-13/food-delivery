package com.example.fooddeliveryandroid.data.repository.productSource

import com.example.fooddeliveryandroid.data.remote.dto.response.ProductResponse
import com.example.fooddeliveryandroid.data.remote.network.api.ProductApi
import javax.inject.Inject

class ProductRemoteDataSource @Inject constructor(
    private val productApi: ProductApi
) {

    suspend fun getProducts(
        executingPointId: Long?
    ): List<ProductResponse> {
        return productApi.getProducts(
            executingPointId
        )
    }


    suspend fun getProductById(
        productId: Long,
        executingPointId: Long?) : ProductResponse {
        return productApi.getProductById(
            productId = productId,
            executingPointId = executingPointId
        )

    }
}