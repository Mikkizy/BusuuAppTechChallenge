package com.mcu.data.repository.model

data class Country(
    val name: String,
    val capital: String?,
    val flag: String,
    val alpha2Code: String,
    val alpha3Code: String,
    val currencies: List<Currency>,
    val population: Long,
    val region: String,
    val subregion: String?,
    val languages: List<Language>
)

data class Currency(
    val code: String?,
    val name: String?,
    val symbol: String?
)

data class Language(
    val iso639_1: String?,
    val iso639_2: String?,
    val name: String?,
    val nativeName: String?
)