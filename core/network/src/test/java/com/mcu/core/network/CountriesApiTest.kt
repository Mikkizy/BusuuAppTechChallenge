package com.mcu.core.network

import com.google.gson.Gson
import com.mcu.core.network.api.CountriesApi
import com.mcu.core.network.domain.model.CountryDtoItem
import com.mcu.core.network.domain.model.CurrencyDto
import com.mcu.core.network.domain.model.FlagsDto
import com.mcu.core.network.domain.model.LanguageDto
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.test.assertEquals

class CountriesApiTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var api: CountriesApi
    private val gson = Gson()

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        api = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CountriesApi::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `getAllCountries returns list of countries`() = runTest {
        // Given
        val mockCountries = listOf(
            createMockCountryDto("United States", "US", "USA"),
            createMockCountryDto("Canada", "CA", "CAN")
        )
        val jsonResponse = gson.toJson(mockCountries)

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(jsonResponse)
        )

        // When
        val result = api.getAllCountries()

        // Then
        assertEquals(2, result.size)
        assertEquals("United States", result[0].name)
        assertEquals("Canada", result[1].name)
    }

    @Test
    fun `searchCountriesByName returns filtered countries`() = runTest {
        // Given
        val searchQuery = "United"
        val mockCountries = listOf(
            createMockCountryDto("United States", "US", "USA"),
            createMockCountryDto("United Kingdom", "GB", "GBR")
        )
        val jsonResponse = gson.toJson(mockCountries)

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(jsonResponse)
        )

        // When
        val result = api.searchCountriesByName(searchQuery)

        // Then
        assertEquals(2, result.size)
        assertEquals("United States", result[0].name)
        assertEquals("United Kingdom", result[1].name)
    }

    @Test
    fun `getCountryByCode returns single country`() = runTest {
        // Given
        val countryCode = "US"
        val mockCountry = createMockCountryDto("United States", "US", "USA")
        val jsonResponse = gson.toJson(mockCountry)

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(jsonResponse)
        )

        // When
        val result = api.getCountryByCode(countryCode)

        // Then
        assertEquals("United States", result.name)
        assertEquals("US", result.alpha2Code)
        assertEquals("USA", result.alpha3Code)
    }

    private fun createMockCountryDto(
        name: String,
        alpha2Code: String,
        alpha3Code: String
    ) = CountryDtoItem(
        name = name,
        capital = "Capital",
        flags = FlagsDto(
            svg = "https://example.com/flag.svg",
            png = "https://example.com/flag.png"
        ),
        alpha2Code = alpha2Code,
        alpha3Code = alpha3Code,
        currencies = listOf(
            CurrencyDto(
                code = "USD",
                name = "US Dollar",
                symbol = "$"
            )
        ),
        population = 1000000,
        region = "Americas",
        subregion = "North America",
        languages = listOf(
            LanguageDto(
                iso639_1 = "en",
                iso639_2 = "eng",
                name = "English",
                nativeName = "English"
            )
        )
    )
}