package com.example.kurskotlin.data.repository

import com.example.kurskotlin.data.model.WeatherInfo
import com.example.kurskotlin.data.remote.ApiNinjasService
import com.example.kurskotlin.data.remote.OpenMeteoService

class WeatherRepositoryImpl(
    private val apiNinjasService: ApiNinjasService,
    private val openMeteoService: OpenMeteoService
) : WeatherRepository {

    override suspend fun fetchWeather(cityName: String): WeatherInfo {
        val cityDto = apiNinjasService.searchCity(cityName.trim()).firstOrNull()
            ?: throw CityNotFoundException()

        val weatherResponse = openMeteoService.getWeather(
            latitude = cityDto.latitude,
            longitude = cityDto.longitude
        )

        return WeatherInfo(
            temperatureCelsius = weatherResponse.current.temperature
        )
    }
}

class CityNotFoundException : NoSuchElementException()
