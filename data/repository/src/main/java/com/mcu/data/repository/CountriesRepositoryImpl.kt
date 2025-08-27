package com.mcu.data.repository

import com.mcu.common.Constants
import com.mcu.common.Resource
import com.mcu.common.StringKey
import com.mcu.common.StringProvider
import com.mcu.common.dependency_injection.IoDispatcher
import com.mcu.core.database.dao.CountryDao
import com.mcu.core.network.api.CountriesApi
import com.mcu.data.repository.CountryMapper.toDomain
import com.mcu.data.repository.CountryMapper.toEntity
import com.mcu.data.repository.model.Country
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CountriesRepositoryImpl @Inject constructor(
    private val api: CountriesApi,
    private val dao: CountryDao,
    private val stringProvider: StringProvider,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : CountriesRepository {

    override fun getAllCountries(): Flow<Resource<List<Country>>> = flow {
        emit(Resource.Loading())

        try {
            // First emit cached data if available
            val cachedCountries = dao.getAllCountries().map { entities ->
                entities.map { it.toDomain() }
            }

//            cachedCountries.collect { countries ->
//                if (countries.isNotEmpty()) {
//                    emit(Resource.Success(countries))
//                }
//            }

            val currentCachedCountries = cachedCountries.firstOrNull() // Or .first() if you expect it to always emit at least once
            if (!currentCachedCountries.isNullOrEmpty()) {
                emit(Resource.Success(currentCachedCountries))
            }

            // Check if cache is expired
            val lastUpdateTime = dao.getLastUpdateTime()
            val currentTime = System.currentTimeMillis()
            val cacheExpired = lastUpdateTime == null ||
                    (currentTime - lastUpdateTime) > Constants.CACHE_EXPIRY_TIME

            if (cacheExpired || dao.getCountriesCount() == 0) {
                try {
                    val networkCountries = api.getAllCountries()
                    val domainCountries = networkCountries.map { it.toDomain() }

                    // Update cache
                    dao.clearAllCountries()
                    dao.insertCountries(domainCountries.map { it.toEntity() })

                    emit(Resource.Success(domainCountries))
                } catch (e: Exception) {
                    if (dao.getCountriesCount() == 0) {
                        val errorMessage = stringProvider.getString(
                            StringKey.NETWORK_ERROR_NO_CACHE,
                            e.message ?: "Unknown error"
                        )
                        emit(Resource.Error(errorMessage))
                    }
                    // If we have cached data, we already emitted it above
                }
            }
        } catch (e: Exception) {
            val errorMessage = stringProvider.getString(
                StringKey.FAILED_TO_LOAD_COUNTRIES,
                e.message ?: "Unknown error"
            )
            emit(Resource.Error(errorMessage))
        }
    }.flowOn(ioDispatcher)

    override fun searchCountries(query: String): Flow<Resource<List<Country>>> = flow {
        emit(Resource.Loading())

        try {
            // First search in cache
            dao.searchCountries(query).collect { entities ->
                val countries = entities.map { it.toDomain() }
                emit(Resource.Success(countries))
            }

            // Also try network search if query is specific enough
            if (query.length >= 2) {
                try {
                    val networkResults = api.searchCountriesByName(query)
                    val domainResults = networkResults.map { it.toDomain() }

                    // Update cache with new results
                    dao.insertCountries(domainResults.map { it.toEntity() })

                    emit(Resource.Success(domainResults))
                } catch (e: Exception) {
                    // Network search failed, but we already have cache results
                }
            }
        } catch (e: Exception) {
            val errorMessage = stringProvider.getString(
                StringKey.SEARCH_FAILED,
                e.message ?: "Unknown error"
            )
            emit(Resource.Error(errorMessage))
        }
    }.flowOn(ioDispatcher)

    override suspend fun getCountryByCode(code: String): Resource<Country> {
        return withContext(ioDispatcher) {
            try {
                // Try cache first
                val cachedCountry = dao.getCountryByCode(code)
                if (cachedCountry != null) {
                    return@withContext Resource.Success(cachedCountry.toDomain())
                }

                // Try network
                val networkCountry = api.getCountryByCode(code)
                val domainCountry = networkCountry.toDomain()

                // Cache the result
                dao.insertCountry(domainCountry.toEntity())

                Resource.Success(domainCountry)
            } catch (e: Exception) {
                val errorMessage = stringProvider.getString(
                    StringKey.FAILED_TO_LOAD_COUNTRY,
                    e.message ?: "Unknown error"
                )
                Resource.Error(errorMessage)
            }
        }
    }

    override suspend fun refreshCountries(): Resource<Unit> {
        return withContext(ioDispatcher) {
            try {
                val networkCountries = api.getAllCountries()
                val domainCountries = networkCountries.map { it.toDomain() }

                dao.clearAllCountries()
                dao.insertCountries(domainCountries.map { it.toEntity() })

                Resource.Success(Unit)
            } catch (e: Exception) {
                val errorMessage = stringProvider.getString(
                    StringKey.FAILED_TO_LOAD_COUNTRIES,
                    e.message ?: "Unknown error"
                )
                Resource.Error(errorMessage)
            }
        }
    }
}