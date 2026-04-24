package com.example.kurskotlin.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoService {

    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = CURRENT_FIELDS
    ): OpenMeteoWeatherResponse

    companion object {
        private const val CURRENT_FIELDS = "temperature_2m"
    }
}

data class OpenMeteoWeatherResponse(
    @SerializedName("current") val current: CurrentWeatherDto
)

data class CurrentWeatherDto(
    @SerializedName("temperature_2m") val temperature: Double
)
