package com.example.android.weatherapp.screens


import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.android.weatherapp.network.WeatherData
import com.example.android.weatherapp.ui.theme.LightBlue
import com.example.android.weatherapp.ui.theme.VeryLightBlue
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun MainScreen() {

}

@Composable
fun MainCard(
    currentDay: MutableState<WeatherData>,
    onClickRefresh: () -> Unit,
    onClickSearch: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(5.dp)
            .fillMaxWidth(),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(LightBlue),
            elevation = CardDefaults.cardElevation(0.dp),
            shape = RoundedCornerShape(5.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 5.dp)
                    .padding(top = 5.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${currentDay.value.date} ${currentDay.value.time}",
                        style = TextStyle(color = Color.White, fontSize = 15.sp)
                    )
                    IconButton(
                        onClick = onOpenDrawer
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = Color.White,
                        )
                    }
                }
                Text(
                    text = currentDay.value.cityName,
                    color = Color.White,
                    fontSize = 24.sp
                )
                Text(
                    text = currentDay.value.currentTemp.ifEmpty {
                        "${currentDay.value.maxTemp}º/${currentDay.value.minTemp}º"
                    },
                    color = Color.White,
                    fontSize = 65.sp
                )
                Text(
                    text = currentDay.value.condition,
                    color = Color.White,
                    fontSize = 16.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { onClickSearch() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "${currentDay.value.maxTemp}º/${currentDay.value.minTemp}º",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    IconButton(
                        onClick = { onClickRefresh() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Search",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HoursView(list: List<WeatherData>) {
    LazyRow(
        modifier = Modifier
            .padding(bottom = 5.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        contentPadding = PaddingValues(horizontal = 5.dp)
    ) {
        itemsIndexed(list) { _, item ->
            Card(
                modifier = Modifier
                    .height(IntrinsicSize.Min)
                    .aspectRatio(1f, matchHeightConstraintsFirst = true),
                colors = CardDefaults.cardColors(LightBlue),

                ) {
                Column(
                    modifier = Modifier
                        .padding(5.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = if (item == list[0]) "Сейчас" else item.time)
                    AsyncImage(
                        model = "https:${item.icon}",
                        contentDescription = "Weather icon",
                        modifier = Modifier
                            .size(35.dp)
                            .padding(vertical = 2.dp)
                    )
                    Text(text = item.currentTemp)
                }
            }
        }

    }
}

@Composable
fun DaysView(list: List<WeatherData>) {
    Card(
        modifier = Modifier
            .padding(5.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(VeryLightBlue)
    ) {
        Column(
            modifier = Modifier
                .padding(5.dp)
                .fillMaxWidth()
        ) {
            Text(
                modifier = Modifier.padding(start = 8.dp, bottom = 5.dp),
                text = "Прогноз на ближайшие 3 дня",
                style = TextStyle(fontSize = 16.sp)
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                itemsIndexed(list) { _, item ->
                    Card(
                        colors = CardDefaults.cardColors(LightBlue),
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(text = item.date)
                            AsyncImage(
                                model = "https:${item.icon}",
                                contentDescription = "Weather icon",
                                modifier = Modifier
                                    .size(35.dp)
                            )
                            //Text(text = item.currentTemp.ifEmpty{"Макс:${item.maxTemp}º Мин:${item.minTemp}º"})
                            Text(text = "Макс:${item.maxTemp}º Мин:${item.minTemp}º")
                        }

                    }
                }
            }
        }
    }

}

@Composable
fun DialogSearch(dialogState: MutableState<Boolean>, onSearch: (String) -> Unit) {
    val dialogText = remember {
        mutableStateOf("")
    }
    AlertDialog(
        onDismissRequest = {
            dialogState.value = false
        },
        confirmButton = {
            TextButton(
                onClick = {
                    dialogState.value = false
                    onSearch(dialogText.value)
                }
            ) {
                Text(text = "OK")
            }
        },
        dismissButton = {
            TextButton(
                onClick = { dialogState.value = false }
            ) {
                Text(text = "Cancel")
            }
        },
        title = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Введите название города:")
                TextField(
                    value = dialogText.value,
                    onValueChange = { dialogText.value = it }
                )
            }
        }
    )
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