package com.example.weatherapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.weatherapp.data.local.FavoriteCityDao
import com.example.weatherapp.data.local.FavoriteCityEntity
import com.example.weatherapp.data.local.WeatherCacheDao
import com.example.weatherapp.data.local.WeatherCacheEntity
import com.example.weatherapp.data.remote.CurrentWeatherDto
import com.example.weatherapp.data.remote.DailyWeatherDto
import com.example.weatherapp.data.remote.GeoCityDto
import com.example.weatherapp.data.remote.GeocodingApi
import com.example.weatherapp.data.remote.GeocodingResponseDto
import com.example.weatherapp.data.remote.HourlyWeatherDto
import com.example.weatherapp.data.remote.WeatherApi
import com.example.weatherapp.data.remote.WeatherResponseDto
import com.example.weatherapp.data.repository.FavoriteRepositoryImpl
import com.example.weatherapp.data.repository.WeatherRepositoryImpl
import com.example.weatherapp.domain.usecase.AddFavoriteCityUseCase
import com.example.weatherapp.domain.usecase.DeleteFavoriteCityUseCase
import com.example.weatherapp.domain.usecase.GetFavoriteCitiesUseCase
import com.example.weatherapp.domain.usecase.GetWeatherUseCase
import com.example.weatherapp.presentation.screens.favorites.FavoritesViewModel
import com.example.weatherapp.presentation.screens.home.HomeViewModel
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class LayerIntegrationTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun currentWeatherFlowsFromRemoteDataThroughUseCaseToHomeViewModel() = runTest {
        val viewModel = weatherViewModel(
            WeatherResponseDto(
                current = CurrentWeatherDto(temperature = 21.5, humidity = 64, windSpeed = 8.0)
            )
        )

        viewModel.loadWeather("Тула")
        advanceUntilIdle()

        val state = viewModel.uiState.value ?: error("UI state was not published")
        assertEquals("Тула", state.weatherInfo?.cityName)
        assertEquals(21.5, state.weatherInfo?.temperature ?: 0.0, 0.0)
        assertEquals(64, state.weatherInfo?.humidity)
    }

    @Test
    fun hourlyForecastFlowsThroughRepositoryMappingAndHomeViewModel() = runTest {
        val viewModel = weatherViewModel(
            WeatherResponseDto(
                current = CurrentWeatherDto(18.0, 70, 4.0),
                hourly = HourlyWeatherDto(
                    time = listOf("2026-11-28T18:00", "2026-11-28T19:00"),
                    temperature = listOf(18.0, 17.0),
                    weatherCode = listOf(61, 2),
                    precipitationProbability = listOf(75, 20)
                ),
                daily = DailyWeatherDto(
                    time = listOf("2026-11-28", "2026-11-29"),
                    temperatureMin = listOf(8.0, 7.0),
                    temperatureMax = listOf(18.0, 16.0),
                    weatherCode = listOf(2, 61)
                )
            )
        )

        viewModel.loadWeather("Тула")
        advanceUntilIdle()

        val hourly = viewModel.uiState.value?.weatherInfo?.hourlyForecast.orEmpty()
        assertEquals(2, hourly.size)
        assertEquals("2026-11-28T18:00", hourly.first().time)
        assertEquals(75, hourly.first().precipitationProbability)
        assertEquals(2, viewModel.uiState.value?.weatherInfo?.dailyForecast?.size)
    }

    @Test
    fun favoriteCityFlowsFromLocalDataThroughRepositoryUseCasesToFavoritesViewModel() = runTest {
        val dao = InMemoryFavoriteCityDao()
        val repository = FavoriteRepositoryImpl(dao)
        val added = AddFavoriteCityUseCase(repository)("Воронеж")
        val viewModel = FavoritesViewModel(
            GetFavoriteCitiesUseCase(repository),
            DeleteFavoriteCityUseCase(repository)
        )
        advanceUntilIdle()

        assertEquals(true, added)
        assertEquals(listOf("Воронеж"), viewModel.uiState.value?.cities?.map { it.cityName })
    }

    @Test
    fun weatherRepositoryReturnsCachedForecastWhenNetworkFails() = runTest {
        val cache = InMemoryWeatherCacheDao()
        val cachedWeather = com.example.weatherapp.domain.model.WeatherInfo(
            cityName = "Тула",
            temperature = 12.0,
            humidity = 70,
            windSpeed = 3.0
        )
        cache.save(
            WeatherCacheEntity("Тула", Gson().toJson(cachedWeather), 1234L)
        )

        val repository = WeatherRepositoryImpl(
            weatherApi = object : WeatherApi {
                override suspend fun getCurrentWeather(
                    latitude: Double,
                    longitude: Double,
                    current: String,
                    hourly: String,
                    forecastHours: Int,
                    daily: String,
                    forecastDays: Int,
                    timezone: String
                ): WeatherResponseDto = error("offline")
            },
            geocodingApi = object : GeocodingApi {
                override suspend fun searchCity(
                    cityName: String,
                    count: Int,
                    language: String,
                    format: String
                ): GeocodingResponseDto = error("offline")
            },
            weatherCacheDao = cache
        )

        val result = repository.getWeather("Тула").getOrThrow()

        assertEquals(true, result.isFromCache)
        assertEquals(1234L, result.lastUpdatedAt)
    }

    private fun weatherViewModel(response: WeatherResponseDto): HomeViewModel {
        val repository = WeatherRepositoryImpl(
            weatherApi = object : WeatherApi {
                override suspend fun getCurrentWeather(
                    latitude: Double,
                    longitude: Double,
                    current: String,
                    hourly: String,
                    forecastHours: Int,
                    daily: String,
                    forecastDays: Int,
                    timezone: String
                ) = response
            },
            geocodingApi = object : GeocodingApi {
                override suspend fun searchCity(
                    cityName: String,
                    count: Int,
                    language: String,
                    format: String
                ) = GeocodingResponseDto(listOf(GeoCityDto(cityName, 54.2, 37.6, "Россия", null)))
            },
            weatherCacheDao = InMemoryWeatherCacheDao()
        )
        val favorites = object : com.example.weatherapp.domain.repository.FavoriteRepository {
            override suspend fun addCity(cityName: String) = true
            override suspend fun getCities() = emptyList<FavoriteCityEntity>()
            override suspend fun deleteCity(city: FavoriteCityEntity) = Unit
        }
        return HomeViewModel(
            GetWeatherUseCase(repository),
            AddFavoriteCityUseCase(favorites),
            com.example.weatherapp.domain.usecase.GetPrecipitationAlertUseCase()
        )
    }
}

private class InMemoryFavoriteCityDao : FavoriteCityDao {
    private val cities = mutableListOf<FavoriteCityEntity>()
    private var nextId = 1

    override suspend fun insertCity(city: FavoriteCityEntity) {
        cities += city.copy(id = nextId++)
    }

    override suspend fun getAllCities(): List<FavoriteCityEntity> = cities.toList()

    override suspend fun getCityCount(cityName: String): Int = cities.count { it.cityName == cityName }

    override suspend fun deleteCity(city: FavoriteCityEntity) {
        cities.remove(city)
    }
}

private class InMemoryWeatherCacheDao : WeatherCacheDao {
    private val values = mutableMapOf<String, WeatherCacheEntity>()

    override suspend fun get(cityName: String): WeatherCacheEntity? = values[cityName]

    override suspend fun save(cache: WeatherCacheEntity) {
        values[cache.cityName] = cache
    }
}
