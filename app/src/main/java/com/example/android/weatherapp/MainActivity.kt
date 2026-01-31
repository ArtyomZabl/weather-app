package com.example.android.weatherapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.android.weatherapp.screens.MainCard
import com.example.android.weatherapp.screens.TabLayout
import com.example.android.weatherapp.ui.theme.WeatherAppTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private var locationText by mutableStateOf("Нажмите кнопку для получения координат")
private var latitude by mutableStateOf(0.0)
private var longitude by mutableStateOf(0.0)

class MainActivity : ComponentActivity() {
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            getLastLocation()
        } else {
            locationText = "Разрешение отклонено"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        checkPermissionsAndGetLocation()

        enableEdgeToEdge()
        setContent {
            val state = remember { mutableStateOf("Unknown") }

            LaunchedEffect(latitude, longitude) {
                if (latitude != 0.0 && longitude != 0.0) {
                    getRespond(latitude.toString(), longitude.toString(), state)
                }
            }
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    Image(
                        modifier = Modifier.fillMaxSize(),
                        painter = painterResource(id = R.drawable.weather_background),
                        contentDescription = "Weather background",
                        contentScale = ContentScale.FillBounds)
                    Column(modifier = Modifier.fillMaxWidth()){
                        MainCard()
                        TabLayout()
                    }

                }
            }
        }
    }

    fun checkPermissionsAndGetLocation() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                getLastLocation()
            }

            else -> {
                requestPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    private fun getLastLocation() {
        try {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        latitude = location.latitude
                        longitude = location.longitude
                        locationText = "Данные получены!"
                        Log.d("Retrofit", "Latitude: $latitude")
                        Log.d("Retrofit", "Longitude: $longitude")
                    } else {
                        locationText = "Не удалось получить GPS данные"
                    }
                }
        } catch (e: SecurityException) {
            locationText = "Ошибка прав доступа"
        }
    }
}


@Composable
fun Greeting(name: String, latitude: String, longitude: String) {
    val state = remember { mutableStateOf("Unknow") }
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .padding(5.dp)
                .fillMaxHeight(0.5f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Температура ${state.value}",
                fontSize = 18.sp,
                lineHeight = 24.sp
            )
        }
        Box(
            modifier = Modifier
                .padding(5.dp)
                .fillMaxSize()
                .background(Color.Green),
            contentAlignment = Alignment.BottomCenter
        ) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    getRespond(latitude = latitude, longitude = longitude, state = state)
                },
            ) {
                Text(
                    text = "REFRESH",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                )
            }
        }
    }


}

val retrofit = Retrofit.Builder()
    .addConverterFactory(ScalarsConverterFactory.create())
    .baseUrl("https://api.weatherapi.com/")
    .build()


interface WeatherApiService {
    @GET("v1/forecast.json")
    fun getTemp(
        @Query("q") q: String,
        @Query("key") key: String,
        @Query("lang") lang: String = "ru",
        @Query("days") days: String = "3",
    ): Call<String>
}

object WeatherApi {
    val retrofitService: WeatherApiService by lazy {
        retrofit.create(WeatherApiService::class.java)
    }
}

fun getRespond(latitude: String, longitude: String, state: MutableState<String>) {
    val q = "$latitude,$longitude"
    WeatherApi.retrofitService.getTemp(q, Constance.API_KEY)
        .enqueue(object : Callback<String> {
            override fun onResponse(call: Call<String>, response: Response<String>) {
                if (response.isSuccessful) {
                    Log.d("Retrofit", "Success: ${response.body()}")
                    state.value = response.body().toString()
                } else {
                    Log.e("Retrofit", "Error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<String>, t: Throwable) {
                Log.e("Retrofit", "Failure: ${t.message}")
            }
        })
}

