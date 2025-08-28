package com.mcu.feature.country_details

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.mcu.common.Resource
import com.mcu.data.repository.CountriesRepository
import com.mcu.data.repository.model.Country
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CountryDetailsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val repository = mockk<CountriesRepository>()
    private lateinit var viewModel: CountryDetailsViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        viewModel = CountryDetailsViewModel(repository)
    }

    @Test
    fun `initial state is empty and not loading`() {
        // Then
        assertNull(viewModel.uiState.value.country)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }



    @Test
    fun `onRetryClicked calls loadCountry again`() = runTest(testDispatcher) {
        // Given
        val countryCode = "US"
        val mockCountry = createMockCountry(countryCode)
        coEvery { repository.getCountryByCode(countryCode) } returns Resource.Success(mockCountry)

        // When
        viewModel.onRetryClicked(countryCode)
        advanceUntilIdle()

        // Then
        coVerify { repository.getCountryByCode(countryCode) }
        assertEquals(mockCountry, viewModel.uiState.value.country)
    }



    private fun createMockCountry(alpha2Code: String) = Country(
        name = "Test Country $alpha2Code",
        capital = "Test Capital",
        flag = "https://example.com/flag.svg",
        alpha2Code = alpha2Code,
        alpha3Code = "${alpha2Code}T",
        currencies = emptyList(),
        population = 1000000,
        region = "Test Region",
        subregion = "Test Subregion",
        languages = emptyList()
    )
}