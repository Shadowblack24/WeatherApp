package com.example.weatherapp.domain.repository

import com.example.weatherapp.domain.model.WeatherInfo

interface WeatherRepository {

    suspend fun getWeather(cityName: String): Result<WeatherInfo>

    suspend fun getWeatherByCoordinates(
        latitude: Double,
        longitude: Double,
        displayName: String = "Моё местоположение"
    ): Result<WeatherInfo> = getWeather(displayName)
}