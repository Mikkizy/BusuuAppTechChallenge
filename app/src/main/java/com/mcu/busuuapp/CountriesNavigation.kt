package com.mcu.busuuapp

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mcu.feature.countries.CountriesScreen
import com.mcu.feature.country_details.CountryDetailsScreen

@Composable
fun CountriesNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "countries"
    ) {
        composable("countries") {
            CountriesScreen(
                onCountryClick = { countryCode ->
                    navController.navigate("country_details/$countryCode")
                }
            )
        }

        composable("country_details/{countryCode}") { backStackEntry ->
            val countryCode = backStackEntry.arguments?.getString("countryCode") ?: ""
            CountryDetailsScreen(
                countryCode = countryCode,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}