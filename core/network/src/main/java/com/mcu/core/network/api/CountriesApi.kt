package com.mcu.core.network.api

import com.mcu.core.network.domain.model.CountryDto
import com.mcu.core.network.domain.model.CountryDtoItem
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface CountriesApi {

    @GET("all")
    suspend fun getAllCountries(
        @Query("fields") fields: String = "name,capital,flags,alpha2Code,alpha3Code,currencies,population,region,languages,subregion"
    ): List<CountryDtoItem>

    @GET("name/{name}")
    suspend fun searchCountriesByName(@Path("name") name: String): List<CountryDtoItem>

    @GET("alpha/{code}")
    suspend fun getCountryByCode(@Path("code") code: String): CountryDtoItem
}