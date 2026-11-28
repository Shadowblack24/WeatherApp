package com.example.weatherapp.domain.usecase

import com.example.weatherapp.domain.model.HourlyForecast
import javax.inject.Inject

data class PrecipitationAlert(
    val time: String,
    val probability: Int
)

class GetPrecipitationAlertUseCase @Inject constructor(
    private val threshold: Int = DEFAULT_THRESHOLD
) {
    operator fun invoke(forecast: List<HourlyForecast>): PrecipitationAlert? {
        return forecast
            .asSequence()
            .take(MAX_FORECAST_HOURS)
            .firstOrNull { it.precipitationProbability >= threshold }
            ?.let { matchingHour ->
                PrecipitationAlert(
                    time = matchingHour.time,
                    probability = matchingHour.precipitationProbability
                )
            }
    }

    private companion object {
        const val DEFAULT_THRESHOLD = 60
        const val MAX_FORECAST_HOURS = 24
    }
}
