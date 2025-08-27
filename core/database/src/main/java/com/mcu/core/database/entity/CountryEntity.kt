package com.mcu.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "countries")
data class CountryEntity(
    @PrimaryKey
    val alpha2Code: String,
    val alpha3Code: String,
    val name: String,
    val capital: String?,
    val flag: String,
    val currencies: String?, // JSON string
    val population: Long,
    val region: String,
    val subregion: String?,
    val languages: String?, // JSON string
    val lastUpdated: Long = System.currentTimeMillis()
)