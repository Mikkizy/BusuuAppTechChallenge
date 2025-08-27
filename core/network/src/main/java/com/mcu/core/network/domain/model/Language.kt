package com.mcu.core.network.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class LanguageDto(
    val iso639_1: String? = null,
    val iso639_2: String? = null,
    val name: String? = null,
    val nativeName: String? = null
)