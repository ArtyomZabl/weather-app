package com.example.android.weatherapp.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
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
import com.example.android.weatherapp.ui.theme.LightBlue
import com.example.android.weatherapp.ui.theme.WeatherAppTheme
import org.json.JSONObject
import kotlin.concurrent.timer

@Composable
fun MainList(list: List<WeatherData>, currentDay: MutableState<WeatherData>, index: Int){
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(
            list
        ) { _, item ->
            ListItem(item, currentDay, index)
        }

    }
}

@Composable
fun ListItem(item: WeatherData, currentDay: MutableState<WeatherData>, index: Int) {
    Card(
        modifier = Modifier
            .padding(top = 3.dp)
            .fillMaxWidth().clickable{
                if (item.hours.isEmpty()) return@clickable
                currentDay.value = item
            },
        colors = CardDefaults.cardColors(LightBlue),
        elevation = CardDefaults.cardElevation( 0.dp),
        shape = RoundedCornerShape(5.dp)
    ){
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Column(
                modifier = Modifier.padding(start = 8.dp, top = 5.dp, bottom = 5.dp)
            ){
                Text(text = if (index == 0) item.time else item.date)
                Text(
                    text = item.condition, style = TextStyle(color = Color.White)
                )
            }
            Text(
                text = item.currentTemp.ifEmpty {"${item.maxTemp}º/${item.minTemp}º"},
                style = TextStyle(fontSize = 24.sp, color = Color.White)
            )
            AsyncImage(
                model = "https:${item.icon}",
                contentDescription = "Weather icon",
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(35.dp),
            )

        }
    }
}

