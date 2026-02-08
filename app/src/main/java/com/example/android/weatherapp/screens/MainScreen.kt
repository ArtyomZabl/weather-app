package com.example.android.weatherapp.screens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.android.weatherapp.network.WeatherData
import com.example.android.weatherapp.ui.theme.DarkBlue
import com.example.android.weatherapp.ui.theme.LightBlue
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun MainCard(
    currentDay: MutableState<WeatherData>,
    onClickRefresh: () -> Unit,
    onClickSearch: () -> Unit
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
                    AsyncImage(
                        model = "https:${currentDay.value.icon}",
                        contentDescription = "Weather icon",
                        modifier = Modifier.size(35.dp)
                    )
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
fun TabLayout(listDays: MutableState<List<WeatherData>>, currentDay: MutableState<WeatherData>) {
    val tabList = listOf("HOURS", "DAYS")
    val pagerState = rememberPagerState(pageCount = { tabList.size })
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .padding(horizontal = 5.dp)
            .clip(RoundedCornerShape(5.dp))
            .fillMaxWidth(),
    ) {
        TabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = LightBlue,
            contentColor = Color.White,
            indicator = { pos ->
                if (pagerState.currentPage < tabList.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(pos[pagerState.currentPage]),
                        color = DarkBlue
                    )
                }
            }
        ) {
            tabList.forEachIndexed { index, text ->
                Tab(
                    selected = false,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    text = {
                        Text(text = text, style = TextStyle(color = Color.White))
                    }
                )
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1.0f)
        ) { index ->
            val list = when (index) {
                0 -> getWeatherByHours(currentDay.value.hours)
                1 -> listDays.value
                else -> listDays.value
            }
            MainList(list, currentDay, index)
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

fun getWeatherByHours(listHours: String): List<WeatherData> {
    if (listHours.isEmpty()) return listOf()
    val hoursArray = JSONArray(listHours)
    val hours = ArrayList<WeatherData>()
    for (i in 0 until hoursArray.length()) {
        val item = hoursArray[i] as JSONObject

        val dateTime = item.getString("time").split(" ")
        val date = dateTime[0]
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
    return hours
}