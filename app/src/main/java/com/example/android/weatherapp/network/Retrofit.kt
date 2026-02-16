package com.example.android.weatherapp.network

import android.util.Log
import androidx.compose.runtime.MutableState
import com.example.android.weatherapp.Constance
import com.example.android.weatherapp.getDataByDays
import com.example.android.weatherapp.uiState.WeatherUiState
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

val retrofit = Retrofit.Builder()
    .addConverterFactory(ScalarsConverterFactory.create())
    .baseUrl("https://api.weatherapi.com/")
    .build()


interface WeatherApiService {
    @GET("v1/forecast.json")
    suspend fun getData(
        @Query("q") q: String,
        @Query("key") key: String,
        @Query("lang") lang: String = "ru",
        @Query("days") days: String = "3",
    ): String
}

object WeatherApi {
    val retrofitService: WeatherApiService by lazy {
        retrofit.create(WeatherApiService::class.java)
    }
}

suspend fun getResponse(
    latitude: String,
    longitude: String,
    daysList: MutableState<List<WeatherData>>,
    currentDay: MutableState<WeatherData>,
    uiState: MutableState<WeatherUiState>
) {
    uiState.value = WeatherUiState.Loading
    val q = "$latitude,$longitude"
    try {
        val response = WeatherApi.retrofitService.getData(q, Constance.API_KEY)
        Log.d("Retrofit", "Success: $response")
        daysList.value = getDataByDays(response)
        currentDay.value = daysList.value[0]
        uiState.value = WeatherUiState.Success(daysList.value)

    } catch (e: Exception) {
        uiState.value = WeatherUiState.Error
        Log.d("Retrofit", "Failed: ${e.message}")
    }
}