package com.example.android.weatherapp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat
import com.example.android.weatherapp.drawer.Drawer
import com.example.android.weatherapp.drawer.DrawerDatabase
import com.example.android.weatherapp.drawer.DrawerItem
import com.example.android.weatherapp.drawer.DrawerItemRepository
import com.example.android.weatherapp.network.WeatherData
import com.example.android.weatherapp.screens.DaysView
import com.example.android.weatherapp.screens.DialogSearch
import com.example.android.weatherapp.screens.HoursView
import com.example.android.weatherapp.screens.MainCard
import com.example.android.weatherapp.screens.getWeatherByHours
import com.example.android.weatherapp.uiState.ErrorScreen
import com.example.android.weatherapp.uiState.LoadingScreen
import com.example.android.weatherapp.uiState.WeatherUiState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.coroutines.resume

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

        val drawerItemRepository: DrawerItemRepository by lazy {
            DrawerItemRepository(DrawerDatabase.getDatabase(this).drawerItemDao())
        }

        enableEdgeToEdge()
        setContent {
            val coroutineScope = rememberCoroutineScope()
            val daysList = remember { mutableStateOf(listOf<WeatherData>()) }
            val uiState = remember {mutableStateOf<WeatherUiState>(WeatherUiState.Loading)}
            val currentDay = remember {
                //mutableStateOf<WeatherData>(null)
                mutableStateOf(
                    WeatherData(
                        cityName = "",
                        time = "",
                        date = "",
                        currentTemp = "10.0",
                        condition = "",
                        icon = "",
                        maxTemp = "10.0",
                        minTemp = "10.0",
                        hours = ""
                    )
                )
            }
            val dialogState = remember { mutableStateOf(false) }
            val itemsList by drawerItemRepository.getAllItems()
                .collectAsState(initial = emptyList())

            val name = remember { mutableStateOf("") }
            val region = remember { mutableStateOf("") }
            val country = remember { mutableStateOf("") }

            if (dialogState.value) {
                DialogSearch(dialogState, onSearch = { cityName ->
                    coroutineScope.launch {
                        val result = getLatLonFromLocationName(this@MainActivity, cityName)
                        Log.d("Retrofit", "result: $latitude, $longitude")

                        if (result == "Success find Lat,Lng") {
                            getResponse(
                                latitude.toString(),
                                longitude.toString(),
                                daysList,
                                currentDay,
                                name,
                                region,
                                country,
                                uiState
                            )
                        }

                        val newItem = DrawerItem(
                            name = name.value,
                            region = region.value,
                            country = country.value
                        )

                        val isAlreadyExist = itemsList.any {
                            it.name == newItem.name && it.region == newItem.region && it.country == newItem.country
                        }
                        if (!isAlreadyExist) {
                            drawerItemRepository.insertItem(newItem)
                        }
                    }
                })
            }

            LaunchedEffect(latitude, longitude) {
                if (latitude != 0.0 && longitude != 0.0) {
                    getResponse(
                        latitude.toString(),
                        longitude.toString(),
                        daysList,
                        currentDay,
                        name,
                        region,
                        country,
                        uiState
                    )
                }
            }

            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                Box(modifier = Modifier.padding(innerPadding)) {
                    Image(
                        modifier = Modifier.fillMaxSize(),
                        painter = painterResource(id = R.drawable.weather_background),
                        contentDescription = "Weather background",
                        contentScale = ContentScale.FillBounds
                    )
                    when (uiState.value) {
                        is WeatherUiState.Loading -> {

                            LoadingScreen()
                        }
                        is WeatherUiState.Error -> {
                            ErrorScreen(tryAgain = {
                                coroutineScope.launch {
                                    getResponse(
                                        latitude.toString(),
                                        longitude.toString(),
                                        daysList,
                                        currentDay,
                                        name,
                                        region,
                                        country,
                                        uiState
                                    )
                                }
                            })
                        }
                        is WeatherUiState.Success -> {
                            Drawer(
                                itemList = itemsList,
                                drawerItemRepository = drawerItemRepository,
                                dialogState = dialogState,
                                name = name,
                                onClickCity = {
                                    coroutineScope.launch {
                                        getLatLonFromLocationName(this@MainActivity, name.value)
                                        getResponse(
                                            latitude.toString(),
                                            longitude.toString(),
                                            daysList,
                                            currentDay,
                                            name,
                                            region,
                                            country,
                                            uiState
                                        )
                                    }
                                }
                            ) { openDrawer ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    MainCard(
                                        currentDay,
                                        onClickRefresh = {
                                            coroutineScope.launch {
                                                getResponse(
                                                    latitude.toString(),
                                                    longitude.toString(),
                                                    daysList,
                                                    currentDay,
                                                    name,
                                                    region,
                                                    country,
                                                    uiState
                                                )
                                            }
                                        },
                                        onClickSearch = {
                                            dialogState.value = true
                                        },
                                        onOpenDrawer = openDrawer
                                    )
                                    HoursView(
                                        list = getWeatherByHours(
                                            currentDay.value.hours,
                                            daysList.value
                                        )
                                    )
                                    DaysView(list = daysList.value)
                                }
                            }
                        }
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
    name: MutableState<String>,
    region: MutableState<String>,
    country: MutableState<String>,
    uiState: MutableState<WeatherUiState>
) {
    uiState.value = WeatherUiState.Loading
    val q = "$latitude,$longitude"
    try {
        val response = WeatherApi.retrofitService.getData(q, Constance.API_KEY)
        Log.d("Retrofit", "Success: $response")
        daysList.value = getDataByDays(response, name, region, country)
        currentDay.value = daysList.value[0]
        uiState.value = WeatherUiState.Success(daysList.value)

    } catch (e: Exception) {
        uiState.value = WeatherUiState.Error
        Log.d("Retrofit", "Failed: ${e.message}")
    }
}


fun getDataByDays(
    response: String,
    name: MutableState<String>,
    region: MutableState<String>,
    country: MutableState<String>
): List<WeatherData> {
    if (response.isEmpty()) return listOf()
    val mainObject = JSONObject(response)
    val list = ArrayList<WeatherData>()
    val cityName = mainObject.getJSONObject("location").getString("name")

    name.value = cityName
    region.value = mainObject.getJSONObject("location").getString("region")
    country.value = mainObject.getJSONObject("location").getString("country")

    val days = mainObject.getJSONObject("forecast").getJSONArray("forecastday")
    for (i in 0 until days.length()) {
        val item = days[i] as JSONObject

        val date = LocalDate.parse(item.getString("date"))
            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))

        list.add(
            WeatherData(
                cityName = cityName,
                time = "",
                currentTemp = "",
                condition = item.getJSONObject("day").getJSONObject("condition")
                    .getString("text"),
                icon = item.getJSONObject("day").getJSONObject("condition").getString("icon"),
                date = date,
                maxTemp = item.getJSONObject("day").getString("maxtemp_c").toFloat().toInt()
                    .toString(),
                minTemp = item.getJSONObject("day").getString("mintemp_c").toFloat().toInt()
                    .toString(),
                hours = item.getJSONArray("hour").toString()
            ),
        )
    }

    val dateTime = mainObject.getJSONObject("current").getString("last_updated").split(" ")
    val date = LocalDate.parse(dateTime[0]).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    val time = dateTime[1]

    list[0] = list[0].copy(
        time = time,
        date = date,
        currentTemp = mainObject.getJSONObject("current").getString("temp_c").toFloat().toInt()
            .toString() + "º"
    )

    return list
}


suspend fun getLatLonFromLocationName(
    context: Context,
    locationName: String,
): String {
    val coder = Geocoder(context)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { continuation ->
            coder.getFromLocationName(locationName, 1) { addresses ->
                if (addresses.isNotEmpty()) {
                    val address = addresses[0]
                    latitude = address.latitude
                    longitude = address.longitude

                    continuation.resume("Success find Lat,Lng")
                } else {
                    continuation.resume("Fail to find Lat,Lng")
                }
            }
        }
    } else {
        try {
            @Suppress("DEPRECATION")
            val addresses = coder.getFromLocationName(locationName, 1)
            if (!addresses.isNullOrEmpty()) {
                latitude = addresses[0].latitude
                longitude = addresses[0].longitude

                "Success find Lat,Lng"
            } else {
                "Fail to find Lat,Lng"
            }
        } catch (e: Exception) {
            "Fail to find Lat,Lng"
        }
    }
}
