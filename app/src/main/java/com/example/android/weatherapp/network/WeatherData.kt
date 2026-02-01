package com.example.android.weatherapp.network

data class WeatherData(
    val cityName: String,
    val time: String,
    val date: String,
    val currentTemp: String,
    val condition: String,
    val icon: String,
    val maxTemp: String,
    val minTemp: String,
    val hours: String
)
