package com.mcu.feature.country_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcu.common.Resource
import com.mcu.data.repository.CountriesRepository
import com.mcu.data.repository.model.Country
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CountryDetailsViewModel @Inject constructor(
    private val repository: CountriesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CountryDetailsUiState())
    val uiState: StateFlow<CountryDetailsUiState> = _uiState.asStateFlow()

    fun loadCountry(countryCode: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = repository.getCountryByCode(countryCode)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        country = result.data,
                        isLoading = false,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }

    fun onRetryClicked(countryCode: String) {
        loadCountry(countryCode)
    }
}

data class CountryDetailsUiState(
    val country: Country? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)