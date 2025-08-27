package com.mcu.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mcu.core.database.entity.CountryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CountryDao {

    @Query("SELECT * FROM countries ORDER BY name ASC")
    fun getAllCountries(): Flow<List<CountryEntity>>

    @Query("SELECT * FROM countries WHERE alpha2Code = :code")
    suspend fun getCountryByCode(code: String): CountryEntity?

    @Query("SELECT * FROM countries WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchCountries(query: String): Flow<List<CountryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountries(countries: List<CountryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountry(country: CountryEntity)

    @Query("DELETE FROM countries")
    suspend fun clearAllCountries()

    @Query("SELECT COUNT(*) FROM countries")
    suspend fun getCountriesCount(): Int

    @Query("SELECT lastUpdated FROM countries ORDER BY lastUpdated DESC LIMIT 1")
    suspend fun getLastUpdateTime(): Long?

}