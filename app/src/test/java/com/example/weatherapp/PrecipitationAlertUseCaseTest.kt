package com.example.weatherapp

import com.example.weatherapp.domain.model.HourlyForecast
import com.example.weatherapp.domain.usecase.GetPrecipitationAlertUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PrecipitationAlertUseCaseTest {

    private val forecast = listOf(
        HourlyForecast("2026-11-28T17:00", 12.0, 1, 40),
        HourlyForecast("2026-11-28T18:00", 11.0, 61, 75),
        HourlyForecast("2026-11-28T19:00", 10.0, 63, 80)
    )

    @Test
    fun returnsTheFirstHourAtOrAboveTheConfiguredThreshold() {
        val alert = GetPrecipitationAlertUseCase(threshold = 60)(forecast)

        assertEquals("2026-11-28T18:00", alert?.time)
        assertEquals(75, alert?.probability)
    }

    @Test
    fun returnsNoAlertWhenAllProbabilitiesAreBelowThreshold() {
        val alert = GetPrecipitationAlertUseCase()(forecast.map { it.copy(precipitationProbability = 59) })

        assertNull(alert)
    }

    @Test
    fun ignoresForecastHoursAfterTheFirst24Entries() {
        val first24Hours = List(24) { index ->
            HourlyForecast("2026-11-28T${index.toString().padStart(2, '0')}:00", 10.0, 0, 20)
        }
        val after24Hours = HourlyForecast("2026-11-29T00:00", 10.0, 0, 90)

        val alert = GetPrecipitationAlertUseCase()(first24Hours + after24Hours)

        assertNull(alert)
    }
}
