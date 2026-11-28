package com.example.weatherapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteCityEntity::class, WeatherCacheEntity::class],
    version = 2
)
abstract class WeatherDatabase : RoomDatabase() {

    abstract fun favoriteCityDao(): FavoriteCityDao

    abstract fun weatherCacheDao(): WeatherCacheDao
}