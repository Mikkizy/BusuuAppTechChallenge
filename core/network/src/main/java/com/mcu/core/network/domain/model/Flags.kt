package com.mcu.core.network.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class FlagsDto(
    val png: String? = null,
    val svg: String? = null
)