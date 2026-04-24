package com.example.kurskotlin.data.repository

import com.example.kurskotlin.data.model.WeatherInfo

interface WeatherRepository {
    suspend fun fetchWeather(cityName: String): WeatherInfo
}
