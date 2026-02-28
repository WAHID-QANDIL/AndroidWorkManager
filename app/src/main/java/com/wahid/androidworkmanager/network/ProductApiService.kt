package com.wahid.androidworkmanager.network

import com.wahid.androidworkmanager.model.ProductResponse
import retrofit2.http.GET

interface ProductApiService {

    @GET("products")
    suspend fun getProducts(): ProductResponse
}

