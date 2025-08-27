package com.mcu.core.database.di

import android.content.Context
import androidx.room.Room
import com.mcu.common.Constants
import com.mcu.core.database.CountriesDatabase
import com.mcu.core.database.dao.CountryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideCountriesDatabase(@ApplicationContext context: Context): CountriesDatabase {
        return Room.databaseBuilder(
            context,
            CountriesDatabase::class.java,
            Constants.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideCountryDao(database: CountriesDatabase): CountryDao {
        return database.countryDao()
    }
}