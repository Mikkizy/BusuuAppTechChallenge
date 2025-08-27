package com.mcu.busuuapp

import android.content.Context
import com.mcu.common.StringKey
import com.mcu.common.StringProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StringProviderImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : StringProvider {

    override fun getString(key: StringKey, vararg args: Any): String {
        val resId = when (key) {
            StringKey.NETWORK_ERROR_NO_CACHE -> R.string.network_error_no_cache
            StringKey.FAILED_TO_LOAD_COUNTRIES -> R.string.failed_to_load_countries
            StringKey.SEARCH_FAILED -> R.string.search_failed
            StringKey.FAILED_TO_LOAD_COUNTRY -> R.string.failed_to_load_country
            StringKey.LOADING -> R.string.loading
            StringKey.ERROR_PREFIX -> R.string.error_prefix
        }

        return if (args.isNotEmpty()) {
            context.getString(resId, *args)
        } else {
            context.getString(resId)
        }
    }
}