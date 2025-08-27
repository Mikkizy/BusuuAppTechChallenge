package com.mcu.core.network.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CurrencyDto(
    val code: String? = null,
    val name: String? = null,
    val symbol: String? = null
)