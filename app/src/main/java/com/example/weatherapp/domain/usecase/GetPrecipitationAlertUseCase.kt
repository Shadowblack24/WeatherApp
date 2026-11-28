package com.example.weatherapp.domain.usecase

import com.example.weatherapp.domain.model.HourlyForecast
import javax.inject.Inject

data class PrecipitationAlert(
    val time: String,
    val probability: Int
)

class GetPrecipitationAlertUseCase @Inject constructor(
    private val threshold: Int = 60
) {
    operator fun invoke(forecast: List<HourlyForecast>): PrecipitationAlert? = null
}
