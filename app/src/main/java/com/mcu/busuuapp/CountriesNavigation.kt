package com.mcu.busuuapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mcu.feature.countries.CountriesScreen
import com.mcu.feature.countries.CountriesViewModel
import com.mcu.feature.country_details.CountryDetailsScreen
import com.mcu.feature.country_details.CountryDetailsViewModel

@Composable
fun CountriesNavigation(
    navController: NavHostController = rememberNavController()
) {
    val countriesViewModel: CountriesViewModel = hiltViewModel()
    val countryDetailsViewModel: CountryDetailsViewModel = hiltViewModel()
    NavHost(
        navController = navController,
        startDestination = "countries"
    ) {

        composable("countries") {
            CountriesScreen(
                onRefresh = countriesViewModel::onRefresh,
                onCountryClick = { countryCode ->
                    navController.navigate("country_details/$countryCode")
                },
                uiState = countriesViewModel.uiState.collectAsState().value,
                onSearchQueryChanged = countriesViewModel::onSearchQueryChanged,
                onRetryClicked = countriesViewModel::onRetryClicked,
                searchQuery = countriesViewModel.searchQuery.collectAsState().value
            )
        }

        composable("country_details/{countryCode}") { backStackEntry ->
            val countryCode = backStackEntry.arguments?.getString("countryCode") ?: ""
            CountryDetailsScreen(
                countryCode = countryCode,
                onBackClick = {
                    navController.popBackStack()
                },
                uiState = countryDetailsViewModel.uiState.collectAsState().value,
                loadCountry = countryDetailsViewModel::loadCountry,
                onRetryClicked = countryDetailsViewModel::onRetryClicked
            )
        }
    }
}