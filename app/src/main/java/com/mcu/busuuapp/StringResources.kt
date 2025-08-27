package com.mcu.busuuapp

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Helper object for accessing string resources in a type-safe manner
 */
object StringResources {

    // App
    val APP_NAME = R.string.app_name

    // Navigation and General
    val BACK = R.string.back
    val RETRY = R.string.retry
    val REFRESH = R.string.refresh
    val LOADING = R.string.loading
    val SEARCH = R.string.search

    // Countries Screen
    val COUNTRIES_TITLE = R.string.countries_title
    val SEARCH_COUNTRIES_HINT = R.string.search_countries_hint
    val NO_COUNTRIES_FOUND = R.string.no_countries_found
    val TRY_ADJUSTING_SEARCH = R.string.try_adjusting_search
    val NETWORK_ERROR_NO_CACHE = R.string.network_error_no_cache
    val FAILED_TO_LOAD_COUNTRIES = R.string.failed_to_load_countries
    val SEARCH_FAILED = R.string.search_failed

    // Country Details Screen
    val COUNTRY_DETAILS_TITLE = R.string.country_details_title
    val FAILED_TO_LOAD_COUNTRY = R.string.failed_to_load_country

    // Labels
    val LABEL_NAME = R.string.label_name
    val LABEL_CAPITAL = R.string.label_capital
    val LABEL_REGION = R.string.label_region
    val LABEL_SUBREGION = R.string.label_subregion
     val LABEL_POPULATION = R.string.label_population
     val LABEL_AREA = R.string.label_area
     val LABEL_CURRENCY = R.string.label_currency
     val LABEL_ALPHA2_CODE = R.string.label_alpha2_code
     val LABEL_ALPHA3_CODE = R.string.label_alpha3_code

    // Sections
     val SECTION_BASIC_INFORMATION = R.string.section_basic_information
     val SECTION_COUNTRY_CODES = R.string.section_country_codes
     val SECTION_LANGUAGES = R.string.section_languages
     val SECTION_CURRENCIES = R.string.section_currencies

    // Formatted strings
     val CAPITAL_FORMAT = R.string.capital_format
     val POPULATION_FORMAT = R.string.population_format
     val AREA_FORMAT = R.string.area_format

    // Content descriptions
     val FLAG_DESCRIPTION = R.string.flag_description
     val NO_FLAG_AVAILABLE = R.string.no_flag_available

    // Error messages
     val ERROR_PREFIX = R.string.error_prefix
}

/**
 * Extension function to get formatted strings
 */
fun Context.getFormattedString(@StringRes resId: Int, vararg formatArgs: Any): String {
    return getString(resId, *formatArgs)
}

/**
 * Composable helper for formatted strings
 */
@Composable
fun formattedStringResource(@StringRes resId: Int, vararg formatArgs: Any): String {
    return LocalContext.current.getFormattedString(resId, *formatArgs)
}