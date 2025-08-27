package com.mcu.core.network.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CountryDtoItem(
    val capital: String? = null,
    val currencies: List<CurrencyDto>? = null,
    val alpha2Code: String,
    val alpha3Code: String,
    val flags: FlagsDto? = null,
    val independent: Boolean? = null,
    val languages: List<LanguageDto>? = null,
    val name: String,
    val population: Int? = null,
    val region: String? = null,
    val subregion: String? = null
)