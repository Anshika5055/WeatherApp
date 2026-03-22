package com.example.weatherapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.weatherapp.api.NetworkResponse
import com.example.weatherapp.api.WeatherModel
import androidx.compose.material3.Card

/** WeatherAPI returns icons like "//cdn.weatherapi.com/weather/64x64/day/113.png" (no scheme). */
private fun weatherConditionIconUrl(iconPath: String): String {
    val raw = iconPath.trim()
    if (raw.isEmpty()) return ""
    val sized = raw.replace("64x64", "128x128")
    return when {
        sized.startsWith("http://", ignoreCase = true) ||
            sized.startsWith("https://", ignoreCase = true) -> sized
        sized.startsWith("//") -> "https:$sized"
        else -> "https://$sized"
    }
}
@Composable
fun WeatherPage(viewModel: WeatherViewModel) {
    var city by remember { mutableStateOf("") }
    val weatherResult by viewModel.weatherResult.observeAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = city,
                onValueChange = { city = it },
                label = { Text(text = "Search for any location") }
            )
            IconButton(onClick = { viewModel.getData(city) }) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search for any Locations"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val result = weatherResult) {
            null -> {
                Text(
                    text = "Search for a city to see weather",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
            NetworkResponse.Loading -> {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Loading…", style = MaterialTheme.typography.bodyMedium)
            }
            is NetworkResponse.Error -> {
                Text(
                    text = result.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
            is NetworkResponse.Success<*> -> {
                val data = result.data as? WeatherModel
                if (data != null) {
                    // WeatherDetails must be invoked here — defining it alone does nothing
                    WeatherDetails(data = data)
                    Text(
                        text = data.location.region,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = data.current.condition.text,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Feels like ${data.current.feelslike_c.toInt()}°C · Humidity ${data.current.humidity}% · Wind ${data.current.wind_kph} km/h",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Updated: ${data.current.last_updated}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    Text(text = "Unexpected data format")
                }
            }
        }
    }
}

@Composable
fun WeatherDetails(data: WeatherModel) {
    val context = LocalContext.current
    val iconUrl = remember(data.current.condition.icon) {
        weatherConditionIconUrl(data.current.condition.icon)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Bottom
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Location Icon",
                modifier = Modifier.size(40.dp)
            )
            Text(text = data.location.name, fontSize = 30.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = data.location.country,
                fontSize = 18.sp,
                color = Color.Gray
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "${data.current.temp_c.toInt()} °C",
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        if (iconUrl.isNotEmpty()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(iconUrl)
                    .crossfade(true)
                    // Avoid rare emulator / GPU decode issues with hardware bitmaps
                    .allowHardware(false)
                    .build(),
                contentDescription = data.current.condition.text,
                modifier = Modifier.size(160.dp),
                contentScale = ContentScale.Fit,
            )

        }
        Text(
            text =data.current.condition.text,
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            color =Color.Gray
        )
        Spacer(modifier = Modifier.height(16.dp))
        Card{
            Column(
                modifier = Modifier.fillMaxWidth()
            )
            {
          Row(modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceAround
              ){
            WeatherKeyVal("Humidity",data.current.humidity.toString())
              WeatherKeyVal("Wind Speed",data.current.wind_kph.toString())

          }
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ){
                    WeatherKeyVal("UV Index", data.current.uv.toString())
                    WeatherKeyVal("Rain", "${data.current.precip_mm} mm")
                    WeatherKeyVal("Pressure", "${data.current.pressure_mb} mb")
                    WeatherKeyVal("Visibility", "${data.current.vis_km} km")

                }
            }
        }
    }
}

@Composable
fun WeatherKeyVal(key: String,value:String) {
    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(text =value , fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(text=key, fontWeight = FontWeight.SemiBold,color = Color.Gray)
    }
}