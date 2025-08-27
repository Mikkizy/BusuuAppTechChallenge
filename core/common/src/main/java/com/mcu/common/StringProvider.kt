package com.mcu.common

/**
 * Interface for providing localized strings to modules that don't have direct access to resources
 */
interface StringProvider {
    fun getString(key: StringKey, vararg args: Any): String
}

/**
 * Enum of all string keys used in the application
 */
enum class StringKey {
    NETWORK_ERROR_NO_CACHE,
    FAILED_TO_LOAD_COUNTRIES,
    SEARCH_FAILED,
    FAILED_TO_LOAD_COUNTRY,
    LOADING,
    ERROR_PREFIX
}