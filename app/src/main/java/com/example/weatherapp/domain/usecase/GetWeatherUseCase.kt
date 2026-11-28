package com.example.weatherapp.domain.usecase

import com.example.weatherapp.domain.model.WeatherInfo
import com.example.weatherapp.domain.repository.WeatherRepository
import javax.inject.Inject

class GetWeatherUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {

    suspend operator fun invoke(cityName: String): Result<WeatherInfo> {
        return weatherRepository.getWeather(cityName)
    }

    suspend fun byCoordinates(
        latitude: Double,
        longitude: Double,
        displayName: String = "Моё местоположение"
    ): Result<WeatherInfo> = weatherRepository.getWeatherByCoordinates(latitude, longitude, displayName)
}