package com.example.weatherapp.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.weatherapp.domain.model.WeatherInfo
import com.example.weatherapp.domain.model.weatherDescriptionForCode

@Composable
fun WeatherSummaryCard(
    weather: WeatherInfo,
    isFavorite: Boolean,
    onSaveCity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preferences = LocalContext.current.getSharedPreferences("weather_settings", 0)
    val useFahrenheit = preferences.getBoolean("use_fahrenheit", false)
    val useMetersPerSecond = preferences.getBoolean("use_meters_per_second", false)
    val displayedTemperature = if (useFahrenheit) {
        weather.temperature * 9 / 5 + 32
    } else {
        weather.temperature
    }
    val displayedWind = if (useMetersPerSecond) weather.windSpeed / 3.6 else weather.windSpeed
    val temperatureUnit = if (useFahrenheit) "°F" else "°C"
    val windUnit = if (useMetersPerSecond) "м/с" else "км/ч"

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = weather.cityName,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "${"%.1f".format(displayedTemperature)} $temperatureUnit",
                style = MaterialTheme.typography.displaySmall
            )

            weather.weatherCode?.let { code ->
                Text(weatherDescriptionForCode(code))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Влажность: ${weather.humidity}%")
            Text(text = "Ветер: ${"%.1f".format(displayedWind)} $windUnit")
            weather.pressure?.let { pressure ->
                Text(text = "Давление: ${pressure.toInt()} гПа")
            }
            if (weather.isFromCache) {
                Text(
                    text = "Данные из кэша • обновлено: ${weather.lastUpdatedAt ?: "неизвестно"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            if (isFavorite) {
                Text(
                    text = "Город уже в избранном",
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Button(onClick = onSaveCity) {
                    Text("Добавить в избранное")
                }
            }
        }
    }
}
