package com.example.weatherapp.presentation.screens.settings

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private const val PREFS_NAME = "weather_settings"
private const val USE_FAHRENHEIT = "use_fahrenheit"
private const val USE_METERS_PER_SECOND = "use_meters_per_second"

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    var useFahrenheit by remember { mutableStateOf(preferences.getBoolean(USE_FAHRENHEIT, false)) }
    var useMetersPerSecond by remember {
        mutableStateOf(preferences.getBoolean(USE_METERS_PER_SECOND, false))
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Настройки", style = MaterialTheme.typography.headlineLarge)
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
        ListItem(
            headlineContent = { Text("Температура в °F") },
            supportingContent = { Text("По умолчанию используется °C") },
            trailingContent = {
                Switch(
                    checked = useFahrenheit,
                    onCheckedChange = {
                        useFahrenheit = it
                        preferences.edit().putBoolean(USE_FAHRENHEIT, it).apply()
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        ListItem(
            headlineContent = { Text("Скорость ветра в м/с") },
            supportingContent = { Text("По умолчанию используется км/ч") },
            trailingContent = {
                Switch(
                    checked = useMetersPerSecond,
                    onCheckedChange = {
                        useMetersPerSecond = it
                        preferences.edit().putBoolean(USE_METERS_PER_SECOND, it).apply()
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
        Text("О приложении", style = MaterialTheme.typography.titleMedium)
        Text("Погода+ — прогноз погоды на основе Open-Meteo")
    }
}
