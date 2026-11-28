package com.example.weatherapp.presentation.screens.home

import android.content.res.Configuration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatherapp.presentation.components.HourlyForecastSection
import com.example.weatherapp.presentation.components.DailyForecastSection
import com.example.weatherapp.presentation.components.WeatherSummaryCard
import com.example.weatherapp.ui.theme.WeatherCloud
import com.example.weatherapp.ui.theme.WeatherSky

@Composable
fun HomeScreen(
    selectedCityName: String?,
    isSelectedCityFavorite: Boolean,
    onOpenSearchClick: () -> Unit,
    onOpenDetailsClick: () -> Unit = {},
    onRequestLocation: (HomeViewModel) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {

    val uiState = viewModel.uiState.observeAsState(
        HomeUiState()
    ).value

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val configuration = LocalConfiguration.current

    val isLandscape =
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    LaunchedEffect(selectedCityName) {

        if (!selectedCityName.isNullOrBlank() &&
            !uiState.isLoading &&
            uiState.weatherInfo?.cityName != selectedCityName
        ) {
            viewModel.loadWeather(selectedCityName)
        }
    }

    LaunchedEffect(uiState.message) {

        uiState.message?.let { message ->

            snackbarHostState.showSnackbar(message)

            viewModel.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Brush.verticalGradient(listOf(WeatherSky, WeatherCloud)))
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement =
            if (isLandscape) Arrangement.Top
            else Arrangement.Top
    ) {

        SnackbarHost(
            hostState = snackbarHostState
        )

        Text(
            text = "Погода",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        if (selectedCityName.isNullOrBlank()) {

            Text(
                text = "☀️",
                style = MaterialTheme.typography.displaySmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Город не выбран"
            )

            Text(
                text = "Найдите город, чтобы увидеть актуальный прогноз",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Button(
                onClick = onOpenSearchClick
            ) {
                Text("Выбрать город")
            }

            TextButton(onClick = { onRequestLocation(viewModel) }) {
                Text("Погода по моему местоположению")
            }

            return@Column
        }

        when {

            uiState.isLoading -> {

                CircularProgressIndicator()
            }

            uiState.errorMessage != null -> {

                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Button(
                    onClick = {
                        viewModel.loadWeather(selectedCityName)
                    }
                ) {
                    Text("Повторить")
                }
            }

            uiState.weatherInfo != null -> {

                val weather = uiState.weatherInfo

                WeatherSummaryCard(
                    weather = weather,
                    isFavorite = isSelectedCityFavorite,
                    onSaveCity = viewModel::saveCity,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = onOpenDetailsClick) {
                    Text("Подробный прогноз")
                }

                uiState.precipitationAlert?.let { alert ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = "Возможны осадки в ${alert.time.substringAfter("T").take(5)}. " +
                                "Вероятность — ${alert.probability}%",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(32.dp)
                )

                // Новый блок почасового прогноза
                HourlyForecastSection(
                    hourlyForecast = weather.hourlyForecast,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                DailyForecastSection(
                    dailyForecast = weather.dailyForecast,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(32.dp)
                )

                // Обновление текущей погоды и прогноза
                Button(
                    onClick = {
                        viewModel.loadWeather(selectedCityName)
                    }
                ) {
                    Text("Обновить")
                }
            }
        }
    }
}