package com.example.android.weatherapp

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

@SuppressLint("MissingPermission")
fun FusedLocationProviderClient.getLastLocation(
    context: Context,
    onSuccess: (latitude: Double, longitude: Double, address: Address?) -> Unit,
    onFailure: (String) -> Unit,
) {
    getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { location ->
            if (location != null) {
                val latitude = location.latitude
                val longitude = location.longitude

                val geocoder = Geocoder(context, Locale.getDefault())

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                        onSuccess(latitude, longitude, addresses.firstOrNull())

                        val address = addresses.firstOrNull()
                        Log.d("StarterAddress", "locale:${address?.locale}  ")
                        Log.d(
                            "StarterAddress",
                            "Город:${address?.locality}, Регион:${address?.adminArea}, Страна:${address?.countryName}"
                        )
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                    onSuccess(latitude, longitude, addresses?.firstOrNull())

                    val address = addresses?.firstOrNull()
                    Log.d("StarterAddress", "locale:${address?.locale}  ")
                    Log.d(
                        "StarterAddress",
                        "Город:${address?.locality}, Регион:${address?.adminArea}, Страна:${address?.countryName}"
                    )
                }
                Log.d("Retrofit", "Latitude: $latitude")
                Log.d("Retrofit", "Longitude: $longitude")
            } else {
                onFailure("Не удалось получить GPS данные")
            }
        }
        .addOnFailureListener {
            onFailure(it.message ?: "Ошибка получения данных")
        }
}


suspend fun getLatLonFromLocationName(
    context: Context,
    locationName: String,
    getAddress: (address: Address) -> Unit
): String {
    val coder = Geocoder(context, Locale.getDefault())
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { continuation ->
            coder.getFromLocationName(locationName, 1) { addresses ->
                if (addresses.isNotEmpty()) {
                    getAddress(addresses[0])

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
                getAddress(addresses[0])

                "Success find Lat,Lng"
            } else {
                "Fail to find Lat,Lng"
            }
        } catch (e: Exception) {
            "Fail to find Lat,Lng"
        }
    }

}