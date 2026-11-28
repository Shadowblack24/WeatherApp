package com.example.weatherapp.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.weatherapp.domain.model.DailyForecast
import com.example.weatherapp.domain.model.weatherDescriptionForCode
import kotlin.math.roundToInt

@Composable
fun DailyForecastSection(
    dailyForecast: List<DailyForecast>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Прогноз на 5 дней",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (dailyForecast.isEmpty()) {
            Text("Прогноз по дням недоступен")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                dailyForecast.forEach { forecast ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(forecast.date, style = MaterialTheme.typography.titleMedium)
                            Text(weatherDescriptionForCode(forecast.weatherCode))
                            Text("${forecast.minTemperature.roundToInt()}° / ${forecast.maxTemperature.roundToInt()}°")
                        }
                    }
                }
            }
        }
    }
}
