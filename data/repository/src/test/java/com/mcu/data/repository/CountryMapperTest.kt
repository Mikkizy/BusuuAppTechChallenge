package com.mcu.data.repository

import com.mcu.core.database.entity.CountryEntity
import com.mcu.core.network.domain.model.CountryDtoItem
import com.mcu.core.network.domain.model.CurrencyDto
import com.mcu.core.network.domain.model.FlagsDto
import com.mcu.core.network.domain.model.LanguageDto
import com.mcu.data.repository.CountryMapper.toDomain
import com.mcu.data.repository.CountryMapper.toEntity
import com.mcu.data.repository.model.Country
import com.mcu.data.repository.model.Currency
import com.mcu.data.repository.model.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class CountryMapperTest {

    @Test
    fun `CountryDto toDomain maps correctly`() {
        // Given
        val dto = CountryDtoItem(
            name = "United States",
            capital = "Washington",
            flags = FlagsDto(
                svg = "https://example.com/flag.svg",
                png = "https://example.com/flag.png"
            ),
            alpha2Code = "US",
            alpha3Code = "USA",
            currencies = listOf(
                CurrencyDto(
                    code = "USD",
                    name = "US Dollar",
                    symbol = "$"
                )
            ),
            population = 331000000,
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

        // When
        val domain = dto.toDomain()

        // Then
        assertEquals("United States", domain.name)
        assertEquals("Washington", domain.capital)
        assertEquals("https://example.com/flag.svg", domain.flag) // Should prefer SVG
        assertEquals("US", domain.alpha2Code)
        assertEquals("USA", domain.alpha3Code)
        assertEquals(331000000, domain.population)
        assertEquals("Americas", domain.region)
        assertEquals("North America", domain.subregion)
        assertEquals(1, domain.currencies.size)
        assertEquals("USD", domain.currencies.first().code)
        assertEquals(1, domain.languages.size)
        assertEquals("English", domain.languages.first().name)
    }

    @Test
    fun `CountryDto toDomain prefers SVG over PNG`() {
        // Given
        val dto = CountryDtoItem(
            name = "Test Country",
            capital = null,
            flags = FlagsDto(
                svg = "https://example.com/flag.svg",
                png = "https://example.com/flag.png"
            ),
            alpha2Code = "TC",
            alpha3Code = "TCT",
            currencies = null,
            population = 1000000,
            region = "Test Region",
            subregion = null,
            languages = null
        )

        // When
        val domain = dto.toDomain()

        // Then
        assertEquals("https://example.com/flag.svg", domain.flag)
    }

    @Test
    fun `CountryEntity toDomain maps correctly`() {
        // Given
        val entity = CountryEntity(
            alpha2Code = "US",
            name = "United States",
            capital = "Washington",
            flag = "https://example.com/flag.svg",
            alpha3Code = "USA",
            currencies = """[{"code":"USD","name":"US Dollar","symbol":"$"}]""",
            population = 331000000,
            region = "Americas",
            subregion = "North America",
            languages = """[{"iso639_1":"en","iso639_2":"eng","name":"English","nativeName":"English"}]"""
        )

        // When
        val domain = entity.toDomain()

        // Then
        assertEquals("United States", domain.name)
        assertEquals("Washington", domain.capital)
        assertEquals("https://example.com/flag.svg", domain.flag)
        assertEquals("US", domain.alpha2Code)
        assertEquals("USA", domain.alpha3Code)
        assertEquals(331000000, domain.population)
        assertEquals("Americas", domain.region)
        assertEquals("North America", domain.subregion)
        assertNotNull(domain.currencies)
        assertNotNull(domain.languages)
    }

    @Test
    fun `Country toEntity maps correctly`() {
        // Given
        val domain = Country(
            name = "United States",
            capital = "Washington",
            flag = "https://example.com/flag.svg",
            alpha2Code = "US",
            alpha3Code = "USA",
            currencies = listOf(
                Currency(
                    code = "USD",
                    name = "US Dollar",
                    symbol = "$"
                )
            ),
            population = 331000000,
            region = "Americas",
            subregion = "North America",
            languages = listOf(
                Language(
                    iso639_1 = "en",
                    iso639_2 = "eng",
                    name = "English",
                    nativeName = "English"
                )
            )
        )

        // When
        val entity = domain.toEntity()

        // Then
        assertEquals("US", entity.alpha2Code)
        assertEquals("United States", entity.name)
        assertEquals("Washington", entity.capital)
        assertEquals("https://example.com/flag.svg", entity.flag)
        assertEquals("USA", entity.alpha3Code)
        assertEquals(331000000, entity.population)
        assertEquals("Americas", entity.region)
        assertEquals("North America", entity.subregion)
        assertNotNull(entity.currencies)
        assertNotNull(entity.languages)
    }
}