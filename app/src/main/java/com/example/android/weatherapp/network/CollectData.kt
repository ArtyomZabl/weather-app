package com.example.android.weatherapp.network

import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

fun getDataByDays(
    response: String
): List<WeatherData> {
    if (response.isEmpty()) return listOf()
    val mainObject = JSONObject(response)
    val list = ArrayList<WeatherData>()
    val cityName = mainObject.getJSONObject("location").getString("name")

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



fun getWeatherByHours(
    listHoursOfFirstDay: String,
    listHoursOfSecondDay: List<WeatherData>
): List<WeatherData> {
    if (listHoursOfFirstDay.isEmpty()) return listOf()
    val hoursArray = JSONArray(listHoursOfFirstDay)
    val hours = ArrayList<WeatherData>()

    val actualTime = LocalTime.now().toString().split(":")[0].toInt()

    Log.d("MainScreen", "actualTime: $actualTime")

    for (i in actualTime until hoursArray.length()) {
        val item = hoursArray[i] as JSONObject

        val dateTime = item.getString("time").split(" ")
        val date = LocalDate.parse(dateTime[0]).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        val time = dateTime[1].split(":")[0]

        hours.add(
            WeatherData(
                cityName = "",
                time = time,
                currentTemp = item.getString("temp_c").toFloat().toInt().toString() + "º",
                condition = item.getJSONObject("condition").getString("text"),
                icon = item.getJSONObject("condition").getString("icon"),
                date = date,
                maxTemp = "",
                minTemp = "",
                hours = ""
            )
        )
    }

    if (hours.size < 24 && listHoursOfSecondDay.isNotEmpty()) {
        val secondHoursArray = JSONArray(listHoursOfSecondDay[1].hours)

        for (i in 0 until actualTime) {
            val item = secondHoursArray[i] as JSONObject

            val dateTime = item.getString("time").split(" ")
            val date =
                LocalDate.parse(dateTime[0]).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
            val time = dateTime[1].split(":")[0]

            hours.add(
                WeatherData(
                    cityName = "",
                    time = time,
                    currentTemp = item.getString("temp_c").toFloat().toInt().toString() + "º",
                    condition = item.getJSONObject("condition").getString("text"),
                    icon = item.getJSONObject("condition").getString("icon"),
                    date = date,
                    maxTemp = "",
                    minTemp = "",
                    hours = ""
                )
            )
        }
    }
    return hours
}