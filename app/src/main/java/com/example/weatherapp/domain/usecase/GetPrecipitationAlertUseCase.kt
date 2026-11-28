package com.example.weatherapp.domain.usecase

import com.example.weatherapp.domain.model.HourlyForecast
import javax.inject.Inject

data class PrecipitationAlert(
    val time: String,
    val probability: Int
)

class GetPrecipitationAlertUseCase constructor(
    private val threshold: Int
) {
    @Inject
    constructor() : this(DEFAULT_THRESHOLD)

    operator fun invoke(forecast: List<HourlyForecast>): PrecipitationAlert? {
        val firstQualifyingHour = forecast
            .asSequence()
            .take(MAX_FORECAST_HOURS)
            .firstOrNull(::meetsThreshold)

        return firstQualifyingHour?.toAlert()
    }

    private fun meetsThreshold(forecast: HourlyForecast): Boolean {
        return forecast.precipitationProbability >= threshold
    }

    private fun HourlyForecast.toAlert(): PrecipitationAlert {
        return PrecipitationAlert(
            time = time,
            probability = precipitationProbability
        )
    }

    private companion object {
        const val DEFAULT_THRESHOLD = 60
        const val MAX_FORECAST_HOURS = 24
    }
}
