package com.mcu.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mcu.core.database.dao.CountryDao
import com.mcu.core.database.entity.CountryEntity

@Database(
    entities = [CountryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CountriesDatabase : RoomDatabase() {
    abstract fun countryDao(): CountryDao
}