package com.example.weatherapp.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.weatherapp.domain.model.WeatherInfo
import com.example.weatherapp.domain.model.weatherDescriptionForCode
import com.example.weatherapp.ui.theme.WeatherBlue
import com.example.weatherapp.ui.theme.WeatherCyan
import java.util.Locale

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
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(WeatherBlue, WeatherCyan)),
                    RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(weather.cityName, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        weather.weatherCode?.let(::weatherDescriptionForCode) ?: "Текущая погода",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }
                Text("☀️", style = MaterialTheme.typography.headlineLarge)
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "${String.format(Locale.US, "%.1f", displayedTemperature)} $temperatureUnit",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricChip("Влажность", "${weather.humidity}%", Modifier.weight(1f))
                MetricChip("Ветер", "${String.format(Locale.US, "%.1f", displayedWind)} $windUnit", Modifier.weight(1f))
                weather.pressure?.let { MetricChip("Давление", "${it.toInt()} гПа", Modifier.weight(1f)) }
            }
            if (weather.isFromCache) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Из кэша • обновлено ${weather.lastUpdatedAt ?: "неизвестно"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.82f)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            if (isFavorite) {
                Text("★  Город в избранном", color = Color.White, style = MaterialTheme.typography.titleMedium)
            } else {
                Button(
                    onClick = onSaveCity,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = WeatherBlue)
                ) {
                    Text("Добавить в избранное")
                }
            }
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.75f))
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
}
