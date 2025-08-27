package com.mcu.data.repository

import android.R.attr.name
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mcu.core.database.entity.CountryEntity
import com.mcu.core.network.domain.model.CountryDto
import com.mcu.core.network.domain.model.CountryDtoItem
import com.mcu.core.network.domain.model.CurrencyDto
import com.mcu.core.network.domain.model.LanguageDto
import com.mcu.data.repository.model.Country
import com.mcu.data.repository.model.Currency
import com.mcu.data.repository.model.Language

object CountryMapper {

    private val gson = Gson()

    fun CountryDtoItem.toDomain(): Country {
        return Country(
            name = name,
            capital = capital,
            flag = flags?.svg ?: "",
            alpha2Code = alpha2Code,
            alpha3Code = alpha3Code,
            currencies = currencies?.map { it.toDomain() } ?: emptyList(),
            population = population?.toLong() ?: 0,
            region = region ?: "Unknown",
            subregion = subregion ?: "Unknown",
            languages = languages?.map { it.toDomain() } ?: emptyList()
        )
    }

    fun CountryEntity.toDomain(): Country {
        val currenciesList = try {
            gson.fromJson<List<Currency>>(
                currencies,
                object : TypeToken<List<Currency>>() {}.type
            ) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        val languagesList = try {
            gson.fromJson<List<Language>>(
                languages,
                object : TypeToken<List<Language>>() {}.type
            ) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        return Country(
            name = name,
            capital = capital,
            flag = flag,
            alpha2Code = alpha2Code,
            alpha3Code = alpha3Code,
            currencies = currenciesList,
            population = population,
            region = region,
            subregion = subregion,
            languages = languagesList
        )
    }

    fun Country.toEntity(): CountryEntity {
        return CountryEntity(
            alpha2Code = alpha2Code,
            name = name,
            capital = capital,
            flag = flag,
            alpha3Code = alpha3Code,
            currencies = gson.toJson(currencies),
            population = population,
            region = region,
            subregion = subregion,
            languages = gson.toJson(languages)
        )
    }

    private fun CurrencyDto.toDomain(): Currency {
        return Currency(
            code = code,
            name = name,
            symbol = symbol
        )
    }

    private fun LanguageDto.toDomain(): Language {
        return Language(
            iso639_1 = iso639_1,
            iso639_2 = iso639_2,
            name = name,
            nativeName = nativeName
        )
    }
}