package com.mcu.data.repository


import com.mcu.common.Resource
import com.mcu.common.StringKey
import com.mcu.common.StringProvider
import com.mcu.core.database.dao.CountryDao
import com.mcu.core.database.entity.CountryEntity
import com.mcu.core.network.api.CountriesApi
import com.mcu.core.network.domain.model.CountryDtoItem
import com.mcu.core.network.domain.model.FlagsDto
import com.mcu.data.repository.model.Country
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CountriesRepositoryImplTest {

    private val api = mockk<CountriesApi>()
    private val dao = mockk<CountryDao>()
    private val stringProvider = mockk<StringProvider>()
    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var repository: CountriesRepositoryImpl

    @Before
    fun setup() {
        repository = CountriesRepositoryImpl(api, dao, stringProvider, testDispatcher)

        // Setup default mock responses
        every { stringProvider.getString(any(), *anyVararg()) } returns "Error message"
    }

    @Test
    fun `getAllCountries returns cached data when available and not expired`() = runTest {
        // Given
        val cachedEntities = listOf(createMockCountryEntity())
        coEvery { dao.getAllCountries() } returns flowOf(cachedEntities)
        coEvery { dao.getCountriesCount() } returns 1
        coEvery { dao.getLastUpdateTime() } returns System.currentTimeMillis() // Fresh cache

        // When
        val result = repository.getAllCountries().toList()

        // Then
        assertTrue(result.any { it is Resource.Success })
        val successResult = result.filterIsInstance<Resource.Success<List<Country>>>().first()
        assertEquals(1, successResult.data?.size)
        assertEquals("United States", successResult.data?.first()?.name)

        // Verify no network call was made
        coVerify(exactly = 0) { api.getAllCountries() }
    }

    @Test
    fun `getAllCountries fetches from network when cache is expired`() = runTest {
        // Given
        val cachedEntities = listOf(createMockCountryEntity())
        val networkCountries = listOf(createMockCountryDto())

        coEvery { dao.getAllCountries() } returns flowOf(cachedEntities)
        coEvery { dao.getCountriesCount() } returns 1
        coEvery { dao.getLastUpdateTime() } returns 0L // Expired cache
        coEvery { api.getAllCountries() } returns networkCountries
        coEvery { dao.clearAllCountries() } just Runs
        coEvery { dao.insertCountries(any()) } just Runs

        // When
        val result = repository.getAllCountries().toList()

        // Then
        assertTrue(result.any { it is Resource.Success })
        coVerify { api.getAllCountries() }
        coVerify { dao.clearAllCountries() }
        coVerify { dao.insertCountries(any()) }
    }

    @Test
    fun `getAllCountries returns error when network fails and no cache`() = runTest {
        // Given
        coEvery { dao.getAllCountries() } returns flowOf(emptyList())
        coEvery { dao.getCountriesCount() } returns 0
        coEvery { dao.getLastUpdateTime() } returns null
        coEvery { api.getAllCountries() } throws RuntimeException("Network error")
        every {
            stringProvider.getString(StringKey.NETWORK_ERROR_NO_CACHE, any())
        } returns "Network error and no cached data available"

        // When
        val result = repository.getAllCountries().toList()

        // Then
        assertTrue(result.any { it is Resource.Error })
        val errorResult = result.filterIsInstance<Resource.Error<*>>().first()
        assertEquals("Network error and no cached data available", errorResult.message)
    }

    @Test
    fun `searchCountries returns cache results first`() = runTest {
        // Given
        val query = "United"
        val cachedEntities = listOf(createMockCountryEntity())
        coEvery { dao.searchCountries(query) } returns flowOf(cachedEntities)
        coEvery { api.searchCountriesByName(query) } returns listOf(createMockCountryDto())
        coEvery { dao.insertCountries(any()) } just Runs

        // When
        val result = repository.searchCountries(query).toList()

        // Then
        assertTrue(result.any { it is Resource.Success })
        val successResults = result.filterIsInstance<Resource.Success<List<Country>>>()
        assertTrue(successResults.isNotEmpty())
        assertEquals("United States", successResults.first().data?.first()?.name)
    }

    @Test
    fun `getCountryByCode returns cached country when available`() = runTest {
        // Given
        val countryCode = "US"
        val cachedEntity = createMockCountryEntity()
        coEvery { dao.getCountryByCode(countryCode) } returns cachedEntity

        // When
        val result = repository.getCountryByCode(countryCode)

        // Then
        assertTrue(result is Resource.Success)
        assertEquals("United States", result.data?.name)
        coVerify(exactly = 0) { api.getCountryByCode(any()) }
    }

    @Test
    fun `getCountryByCode fetches from network when not in cache`() = runTest {
        // Given
        val countryCode = "US"
        val networkCountry = createMockCountryDto()
        coEvery { dao.getCountryByCode(countryCode) } returns null
        coEvery { api.getCountryByCode(countryCode) } returns networkCountry
        coEvery { dao.insertCountry(any()) } just Runs

        // When
        val result = repository.getCountryByCode(countryCode)

        // Then
        assertTrue(result is Resource.Success)
        assertEquals("United States", result.data?.name)
        coVerify { api.getCountryByCode(countryCode) }
        coVerify { dao.insertCountry(any()) }
    }

    @Test
    fun `refreshCountries clears cache and fetches fresh data`() = runTest {
        // Given
        val networkCountries = listOf(createMockCountryDto())
        coEvery { api.getAllCountries() } returns networkCountries
        coEvery { dao.clearAllCountries() } just Runs
        coEvery { dao.insertCountries(any()) } just Runs

        // When
        val result = repository.refreshCountries()

        // Then
        assertTrue(result is Resource.Success)
        coVerify { dao.clearAllCountries() }
        coVerify { dao.insertCountries(any()) }
    }

    private fun createMockCountryEntity() = CountryEntity(
        alpha2Code = "US",
        name = "United States",
        capital = "Washington",
        flag = "https://example.com/flag.svg",
        alpha3Code = "USA",
        currencies = "[]",
        population = 331000000,
        region = "Americas",
        subregion = "North America",
        languages = "[]"
    )

    private fun createMockCountryDto() = CountryDtoItem(
        name = "United States",
        capital = "Washington",
        flags = FlagsDto(
            svg = "https://example.com/flag.svg",
            png = "https://example.com/flag.png"
        ),
        alpha2Code = "US",
        alpha3Code = "USA",
        currencies = emptyList(),
        population = 331000000,
        region = "Americas",
        subregion = "North America",
        languages = emptyList()
    )
}