package com.example.kurskotlin.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiNinjasService {

    @GET("v1/city")
    suspend fun searchCity(
        @Query("name") name: String
    ): List<CityDto>
}

data class CityDto(
    @SerializedName("name") val name: String,
    @SerializedName("country") val country: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("population") val population: Int?
)
