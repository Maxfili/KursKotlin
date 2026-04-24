package com.example.kurskotlin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.example.kurskotlin.data.WeatherAppContainer
import com.example.kurskotlin.ui.theme.KursKotlinTheme
import com.example.kurskotlin.ui.weather.WeatherScreen
import com.example.kurskotlin.ui.weather.WeatherViewModel

class MainActivity : ComponentActivity() {

    private val weatherViewModel by viewModels<WeatherViewModel> {
        WeatherViewModel.factory(WeatherAppContainer.weatherRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KursKotlinTheme {
                val uiState by weatherViewModel.uiState.collectAsState()
                WeatherScreen(
                    uiState = uiState,
                    onQueryChange = weatherViewModel::onQueryChange,
                    onSearch = weatherViewModel::search
                )
            }
        }
    }
}
