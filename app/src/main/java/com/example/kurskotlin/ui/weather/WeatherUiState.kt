package com.example.kurskotlin.ui.weather

import com.example.kurskotlin.data.model.WeatherInfo

data class WeatherUiState(
    val cityQuery: String = "",
    val isLoading: Boolean = false,
    val weatherInfo: WeatherInfo? = null,
    val errorMessage: String? = null,
    val hasSearched: Boolean = false
)
