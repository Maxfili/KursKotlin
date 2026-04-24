package com.example.kurskotlin.ui.weather

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kurskotlin.R
import com.example.kurskotlin.data.repository.CityNotFoundException
import com.example.kurskotlin.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class WeatherViewModel(
    application: Application,
    private val weatherRepository: WeatherRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun onQueryChange(query: String) {
        _uiState.update { currentState ->
            currentState.copy(
                cityQuery = query,
                errorMessage = null
            )
        }
    }

    fun search() {
        val query = uiState.value.cityQuery.trim()
        val application = getApplication<Application>()
        if (query.isBlank()) {
            _uiState.update { currentState ->
                currentState.copy(
                    errorMessage = application.getString(R.string.error_empty_city),
                    hasSearched = false
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    hasSearched = true
                )
            }

            runCatching { weatherRepository.fetchWeather(query) }
                .onSuccess { weather ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            weatherInfo = weather,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            weatherInfo = null,
                            errorMessage = throwable.toUserMessage(application)
                        )
                    }
                }
        }
    }

    companion object {
        fun factory(repository: WeatherRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                )
                WeatherViewModel(application, repository)
            }
        }
    }
}

private fun Throwable.toUserMessage(application: Application): String = when (this) {
    is CityNotFoundException -> application.getString(R.string.error_city_not_found)
    is IOException -> application.getString(R.string.error_network)
    is HttpException -> application.getString(R.string.error_server, code())
    else -> message ?: application.getString(R.string.error_weather_load)
}
