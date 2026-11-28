package com.example.weatherapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.example.weatherapp.domain.model.HourlyForecast
import com.example.weatherapp.domain.model.DailyForecast
import com.example.weatherapp.domain.model.WeatherInfo
import com.example.weatherapp.presentation.components.HourlyForecastSection
import com.example.weatherapp.presentation.components.DailyForecastSection
import com.example.weatherapp.presentation.components.WeatherSummaryCard
import com.example.weatherapp.ui.theme.WeatherAppTheme
import org.junit.Rule
import org.junit.Test

class WeatherUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun weatherSummaryDisplaysCityTemperatureAndFavoriteAction() {
        composeRule.setContent {
            WeatherAppTheme {
                WeatherSummaryCard(
                    weather = WeatherInfo("Калуга", 16.5, 58, 5.0),
                    isFavorite = false,
                    onSaveCity = {}
                )
            }
        }

        composeRule.onNodeWithText("Калуга").assertIsDisplayed()
        composeRule.onNodeWithText("16.5 °C").assertIsDisplayed()
        composeRule.onNodeWithText("Добавить в избранное").assertIsDisplayed()
    }

    @Test
    fun hourlyForecastScrollRevealsLaterForecastCards() {
        val forecast = (0..7).map { hour ->
            HourlyForecast(
                time = "2026-11-28T${(16 + hour).toString().padStart(2, '0')}:00",
                temperature = 10.0 + hour,
                weatherCode = 0,
                precipitationProbability = 10
            )
        }
        composeRule.setContent {
            WeatherAppTheme {
                HourlyForecastSection(forecast)
            }
        }

        composeRule.onNodeWithText("Прогноз на 24 часа").assertIsDisplayed()
        composeRule.onNodeWithText("16:00").assertIsDisplayed()
        composeRule.onNodeWithText("+10°").assertIsDisplayed()

        composeRule.onNodeWithTag("hourly_forecast_list").performTouchInput { swipeLeft() }
        composeRule.onNodeWithText("23:00").assertIsDisplayed()
        composeRule.onNodeWithText("+17°", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun dailyForecastDisplaysFiveDaySection() {
        composeRule.setContent {
            WeatherAppTheme {
                DailyForecastSection(
                    (0..4).map { day ->
                        DailyForecast("2026-11-${28 + day}", 5.0, 15.0, 0)
                    }
                )
            }
        }

        composeRule.onNodeWithText("Прогноз на 5 дней").assertIsDisplayed()
        composeRule.onNodeWithText("Суббота").assertIsDisplayed()
        composeRule.onNodeWithText("2026-11-28").assertIsDisplayed()
        composeRule.onAllNodesWithText("5° / 15°").assertCountEquals(5)
    }
}
