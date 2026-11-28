package com.example.weatherapp.presentation.screens.details

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatherapp.presentation.components.DailyForecastSection
import com.example.weatherapp.presentation.components.HourlyForecastSection
import com.example.weatherapp.presentation.components.WeatherSummaryCard
import com.example.weatherapp.presentation.screens.home.HomeUiState
import com.example.weatherapp.presentation.screens.home.HomeViewModel

@Composable
fun DetailedWeatherScreen(
    cityName: String,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState.observeAsState(HomeUiState()).value
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    LaunchedEffect(cityName) {
        viewModel.loadWeather(cityName)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Подробная информация", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))

        when {
            uiState.isLoading -> CircularProgressIndicator()
            uiState.errorMessage != null -> Text(
                text = uiState.errorMessage,
                color = MaterialTheme.colorScheme.error
            )
            uiState.weatherInfo != null -> {
                val weather = uiState.weatherInfo
                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            WeatherSummaryCard(
                                weather = weather,
                                isFavorite = false,
                                onSaveCity = viewModel::saveCity
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            HourlyForecastSection(weather.hourlyForecast)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            DailyForecastSection(weather.dailyForecast)
                        }
                    }
                } else {
                    WeatherSummaryCard(
                        weather = weather,
                        isFavorite = false,
                        onSaveCity = viewModel::saveCity
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    HourlyForecastSection(weather.hourlyForecast)
                    Spacer(modifier = Modifier.height(16.dp))
                    DailyForecastSection(weather.dailyForecast)
                }
            }
        }
    }
}
