package com.example.farmacialagunas.api

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenFdaApiService {
    @GET("drug/label.json")
    fun consultarMedicamentos(
        @Query("search") search: String,
        @Query("limit") limit: Int = 10
    ): Call<FdaResponse>
}