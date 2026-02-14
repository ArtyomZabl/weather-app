package com.example.android.weatherapp.uiState

import com.example.android.weatherapp.network.WeatherData

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(val weatherData: List<WeatherData>) : WeatherUiState
    object Error : WeatherUiState
}