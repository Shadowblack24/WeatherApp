package com.example.weatherapp

import com.example.weatherapp.data.local.FavoriteCityEntity
import com.example.weatherapp.domain.model.WeatherInfo
import com.example.weatherapp.domain.repository.FavoriteRepository
import com.example.weatherapp.domain.repository.WeatherRepository
import com.example.weatherapp.domain.usecase.AddFavoriteCityUseCase
import com.example.weatherapp.domain.usecase.DeleteFavoriteCityUseCase
import com.example.weatherapp.domain.usecase.GetFavoriteCitiesUseCase
import com.example.weatherapp.domain.usecase.GetWeatherUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainUseCaseTest {

    @Test
    fun getWeatherReturnsRepositoryWeatherForAnExistingCity() = runBlocking {
        val expected = WeatherInfo("Москва", -2.0, 80, 12.0)
        val useCase = GetWeatherUseCase(object : WeatherRepository {
            override suspend fun getWeather(cityName: String) = Result.success(expected)
        })

        assertEquals(expected, useCase("Москва").getOrThrow())
    }

    @Test
    fun getWeatherPropagatesRepositoryFailure() = runBlocking {
        val failure = IllegalStateException("network unavailable")
        val useCase = GetWeatherUseCase(object : WeatherRepository {
            override suspend fun getWeather(cityName: String) = Result.failure<WeatherInfo>(failure)
        })

        assertEquals(failure, useCase("Москва").exceptionOrNull())
    }

    @Test
    fun addFavoriteCityReturnsRepositoryResult() = runBlocking {
        val useCase = AddFavoriteCityUseCase(object : FavoriteRepository {
            override suspend fun addCity(cityName: String) = cityName == "Казань"
            override suspend fun getCities() = emptyList<FavoriteCityEntity>()
            override suspend fun deleteCity(city: FavoriteCityEntity) = Unit
        })

        assertTrue(useCase("Казань"))
        assertFalse(useCase("Тула"))
    }

    @Test
    fun deleteFavoriteCityCallsRepositoryWithTheSelectedEntity() = runBlocking {
        var deleted: FavoriteCityEntity? = null
        val useCase = DeleteFavoriteCityUseCase(object : FavoriteRepository {
            override suspend fun addCity(cityName: String) = true
            override suspend fun getCities() = emptyList<FavoriteCityEntity>()
            override suspend fun deleteCity(city: FavoriteCityEntity) {
                deleted = city
            }
        })
        val city = FavoriteCityEntity(id = 7, cityName = "Самара")

        useCase(city)

        assertEquals(city, deleted)
    }

    @Test
    fun getFavoriteCitiesReturnsRepositoryCities() = runBlocking {
        val expected = listOf(FavoriteCityEntity(1, "Омск"), FavoriteCityEntity(2, "Пермь"))
        val useCase = GetFavoriteCitiesUseCase(object : FavoriteRepository {
            override suspend fun addCity(cityName: String) = true
            override suspend fun getCities() = expected
            override suspend fun deleteCity(city: FavoriteCityEntity) = Unit
        })

        assertEquals(expected, useCase())
    }
}
