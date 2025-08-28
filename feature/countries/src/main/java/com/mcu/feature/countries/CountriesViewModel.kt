package com.mcu.feature.countries

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcu.common.Resource
import com.mcu.data.repository.CountriesRepository
import com.mcu.data.repository.model.Country
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CountriesViewModel @Inject constructor(
    private val repository: CountriesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CountriesUiState())
    val uiState: StateFlow<CountriesUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadCountries()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        if (query.trim().isEmpty()) {
            loadCountries()
        } else {
            searchCountries(query.trim())
        }
    }

    fun onRetryClicked() {
        if (_searchQuery.value.trim().isEmpty()) {
            loadCountries()
        } else {
            searchCountries(_searchQuery.value.trim())
        }
    }

    fun onRefresh() {
        viewModelScope.launch {
            repository.refreshCountries()
            loadCountries()
        }
    }

    private fun loadCountries() {
        //Log.d("CountriesViewModel", "Loading all countries")
        repository.getAllCountries().onEach { resource ->
            when (resource) {
                is Resource.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        error = null
                    )
                }
                is Resource.Success -> {
                    //Log.d("CountriesViewModel", "Countries loaded successfully: ${resource.data?.size ?: 0} countries")
                    _uiState.value = _uiState.value.copy(
                        countries = resource.data ?: emptyList(),
                        isLoading = false,
                        error = null
                    )
                }
                is Resource.Error -> {
                    Log.e("CountriesViewModel", "Failed to load countries: ${resource.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = resource.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun searchCountries(query: String) {
        repository.searchCountries(query).onEach { resource ->
            when (resource) {
                is Resource.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        error = null
                    )
                }
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        countries = resource.data ?: emptyList(),
                        isLoading = false,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = resource.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}

data class CountriesUiState(
    val countries: List<Country> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)