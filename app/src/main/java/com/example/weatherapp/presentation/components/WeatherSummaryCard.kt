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
                text = "${weather.temperature} °C",
                style = MaterialTheme.typography.displaySmall
            )

            weather.weatherCode?.let { code ->
                Text(weatherDescriptionForCode(code))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Влажность: ${weather.humidity}%")
            Text(text = "Ветер: ${weather.windSpeed} км/ч")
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
