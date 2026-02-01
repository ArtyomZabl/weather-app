package com.example.android.weatherapp.screens


import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.android.weatherapp.network.WeatherData
import com.example.android.weatherapp.ui.theme.DarkBlue
import com.example.android.weatherapp.ui.theme.LightBlue
import kotlinx.coroutines.launch
import kotlin.String

@Preview(showBackground = true)
@Composable
fun MainCard() {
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
                        text = "20 Jun 2022 13:00",
                        style = TextStyle(color = Color.White, fontSize = 15.sp)
                    )
                    AsyncImage(
                        model = "https://openweathermap.org/img/wn/11d@2x.png",
                        contentDescription = "Weather icon",
                        modifier = Modifier.size(35.dp)

                    )
                }
                Text(
                    text = "Tiraspol",
                    color = Color.White,
                    fontSize = 24.sp
                )
                Text(
                    text = "2ºC",
                    color = Color.White,
                    fontSize = 65.sp
                )
                Text(
                    text = "Cloudy",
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
                        onClick = {

                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "-2ºC/4ºC",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    IconButton(
                        onClick = {

                        }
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
fun TabLayout() {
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
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(
                    listOf(
                        WeatherData(
                            cityName = "Tiraspol",
                            time = "13:00",
                            currentTemp = "13º",
                            condition = "Sunny",
                            icon = "//cdn.weatherapi.com/weather/64x64/day/176.png",
                            date = "",
                            maxTemp = "",
                            minTemp = "",
                            hours = "alksdmalksdmal"
                        ),
                        WeatherData(
                            cityName = "Tiraspol",
                            time = "",
                            currentTemp = "",
                            condition = "Sunny",
                            icon = "//cdn.weatherapi.com/weather/64x64/day/176.png",
                            date = "26/07/2022",
                            maxTemp = "26º",
                            minTemp = "12º",
                            hours = "alksdmalksdmal"
                        )
                    )

                ) { _, item ->
                    ListItem(item)
                }

            }
        }
    }
}