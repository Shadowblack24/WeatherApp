package com.example.weatherapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.weatherapp.data.local.FavoriteCityDao
import com.example.weatherapp.data.local.WeatherDatabase
import com.example.weatherapp.data.local.WeatherCacheDao
import com.example.weatherapp.data.remote.GeocodingApi
import com.example.weatherapp.data.remote.WeatherApi
import com.example.weatherapp.data.repository.FavoriteRepositoryImpl
import com.example.weatherapp.data.repository.WeatherRepositoryImpl
import com.example.weatherapp.domain.repository.FavoriteRepository
import com.example.weatherapp.domain.repository.WeatherRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideWeatherApi(
        okHttpClient: OkHttpClient
    ): WeatherApi {
        return Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGeocodingApi(
        okHttpClient: OkHttpClient
    ): GeocodingApi {
        return Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeocodingApi::class.java)
    }

    @Provides
    @Singleton
    fun provideWeatherRepository(
        weatherApi: WeatherApi,
        geocodingApi: GeocodingApi,
        weatherCacheDao: WeatherCacheDao
    ): WeatherRepository {
        return WeatherRepositoryImpl(
            weatherApi = weatherApi,
            geocodingApi = geocodingApi,
            weatherCacheDao = weatherCacheDao
        )
    }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): WeatherDatabase {
        return Room.databaseBuilder(
            context,
            WeatherDatabase::class.java,
            "weather_database"
        ).addMigrations(WEATHER_DB_MIGRATION_1_2).build()
    }

    @Provides
    @Singleton
    fun provideFavoriteCityDao(
        database: WeatherDatabase
    ): FavoriteCityDao {
        return database.favoriteCityDao()
    }

    @Provides
    @Singleton
    fun provideWeatherCacheDao(
        database: WeatherDatabase
    ): WeatherCacheDao {
        return database.weatherCacheDao()
    }

    @Provides
    @Singleton
    fun provideFavoriteRepository(
        dao: FavoriteCityDao
    ): FavoriteRepository {
        return FavoriteRepositoryImpl(dao)
    }

}

private val WEATHER_DB_MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS weather_cache " +
                "(cityName TEXT NOT NULL, payloadJson TEXT NOT NULL, " +
                "updatedAt INTEGER NOT NULL, PRIMARY KEY(cityName))"
        )
    }
}