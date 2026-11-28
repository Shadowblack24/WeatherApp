package com.example.weatherapp.data.repository

import com.example.weatherapp.data.remote.GeocodingApi
import com.example.weatherapp.data.remote.DailyWeatherDto
import com.example.weatherapp.data.remote.HourlyWeatherDto
import com.example.weatherapp.data.remote.WeatherApi
import com.example.weatherapp.data.local.WeatherCacheDao
import com.example.weatherapp.data.local.WeatherCacheEntity
import com.example.weatherapp.domain.model.DailyForecast
import com.example.weatherapp.domain.model.HourlyForecast
import com.example.weatherapp.domain.model.WeatherInfo
import com.example.weatherapp.domain.repository.WeatherRepository
import com.google.gson.Gson
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    private val weatherApi: WeatherApi,
    private val geocodingApi: GeocodingApi,
    private val weatherCacheDao: WeatherCacheDao
) : WeatherRepository {

    private val gson = Gson()

    override suspend fun getWeather(
        cityName: String
    ): Result<WeatherInfo> {

        return try {

            // Поиск города и получение его координат
            val cityResponse = geocodingApi.searchCity(cityName)

            val city = cityResponse.results?.firstOrNull()
                ?: return Result.failure(
                    Exception("Город не найден")
                )

            // Получение текущей погоды и почасового прогноза
            val weatherResponse = weatherApi.getCurrentWeather(
                latitude = city.latitude,
                longitude = city.longitude
            )

            // Преобразование почасовых данных
            val hourlyForecast = mapHourlyForecast(
                weatherResponse.hourly
            )

            val dailyForecast = mapDailyForecast(
                weatherResponse.daily
            )

            // Формирование итоговой модели погоды
            val weatherInfo = WeatherInfo(
                cityName = city.name,
                temperature = weatherResponse.current.temperature,
                humidity = weatherResponse.current.humidity,
                windSpeed = weatherResponse.current.windSpeed,
                hourlyForecast = hourlyForecast,
                dailyForecast = dailyForecast,
                pressure = weatherResponse.current.pressure,
                weatherCode = weatherResponse.current.weatherCode,
                lastUpdatedAt = System.currentTimeMillis(),
                isFromCache = false
            )

            weatherCacheDao.save(
                WeatherCacheEntity(
                    cityName = cityName,
                    payloadJson = gson.toJson(weatherInfo),
                    updatedAt = weatherInfo.lastUpdatedAt ?: System.currentTimeMillis()
                )
            )

            Result.success(weatherInfo)

        } catch (exception: Exception) {
            val cached = weatherCacheDao.get(cityName)
            if (cached == null) {
                Result.failure(exception)
            } else {
                Result.success(
                    gson.fromJson(cached.payloadJson, WeatherInfo::class.java).copy(
                        lastUpdatedAt = cached.updatedAt,
                        isFromCache = true
                    )
                )
            }
        }
    }

    override suspend fun getWeatherByCoordinates(
        latitude: Double,
        longitude: Double,
        displayName: String
    ): Result<WeatherInfo> {
        return try {
            val weatherResponse = weatherApi.getCurrentWeather(latitude, longitude)
            val weatherInfo = WeatherInfo(
                cityName = displayName,
                temperature = weatherResponse.current.temperature,
                humidity = weatherResponse.current.humidity,
                windSpeed = weatherResponse.current.windSpeed,
                hourlyForecast = mapHourlyForecast(weatherResponse.hourly),
                dailyForecast = mapDailyForecast(weatherResponse.daily),
                pressure = weatherResponse.current.pressure,
                weatherCode = weatherResponse.current.weatherCode,
                lastUpdatedAt = System.currentTimeMillis(),
                isFromCache = false
            )
            weatherCacheDao.save(
                WeatherCacheEntity(
                    cityName = displayName,
                    payloadJson = gson.toJson(weatherInfo),
                    updatedAt = weatherInfo.lastUpdatedAt ?: System.currentTimeMillis()
                )
            )
            Result.success(weatherInfo)
        } catch (exception: Exception) {
            val cached = weatherCacheDao.get(displayName)
            if (cached == null) {
                Result.failure(exception)
            } else {
                Result.success(
                    gson.fromJson(cached.payloadJson, WeatherInfo::class.java).copy(
                        lastUpdatedAt = cached.updatedAt,
                        isFromCache = true
                    )
                )
            }
        }
    }

    /**
     * Преобразует почасовые данные API Open-Meteo
     * в список объектов HourlyForecast.
     */
    private fun mapHourlyForecast(
        hourlyDto: HourlyWeatherDto?
    ): List<HourlyForecast> {

        if (hourlyDto == null) {
            return emptyList()
        }

        val times = hourlyDto.time ?: return emptyList()

        val temperatures =
            hourlyDto.temperature ?: return emptyList()

        val weatherCodes =
            hourlyDto.weatherCode ?: return emptyList()

        val precipitationProbabilities =
            hourlyDto.precipitationProbability ?: return emptyList()

        // Определяем количество доступных записей
        val count = minOf(
            times.size,
            temperatures.size,
            weatherCodes.size,
            precipitationProbabilities.size,
            24
        )

        // Преобразуем данные в список почасовых прогнозов
        return (0 until count).map { index ->

            HourlyForecast(
                time = times[index],
                temperature = temperatures[index],
                weatherCode = weatherCodes[index],
                precipitationProbability =
                    precipitationProbabilities[index]
            )
        }
    }

    private fun mapDailyForecast(
        dailyDto: DailyWeatherDto?
    ): List<DailyForecast> {
        if (dailyDto == null) return emptyList()

        val dates = dailyDto.time ?: return emptyList()
        val minimums = dailyDto.temperatureMin ?: return emptyList()
        val maximums = dailyDto.temperatureMax ?: return emptyList()
        val weatherCodes = dailyDto.weatherCode ?: return emptyList()
        val count = minOf(dates.size, minimums.size, maximums.size, weatherCodes.size, 5)

        return (0 until count).map { index ->
            DailyForecast(
                date = dates[index],
                minTemperature = minimums[index],
                maxTemperature = maximums[index],
                weatherCode = weatherCodes[index]
            )
        }
    }
}