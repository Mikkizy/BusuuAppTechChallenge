package com.mcu.data.repository

import com.mcu.common.Resource
import com.mcu.data.repository.model.Country
import kotlinx.coroutines.flow.Flow

interface CountriesRepository {
    fun getAllCountries(): Flow<Resource<List<Country>>>
    fun searchCountries(query: String): Flow<Resource<List<Country>>>
    suspend fun getCountryByCode(code: String): Resource<Country>
    suspend fun refreshCountries(): Resource<Unit>
}