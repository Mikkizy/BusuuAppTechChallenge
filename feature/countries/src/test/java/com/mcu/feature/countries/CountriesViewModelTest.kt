package com.mcu.feature.countries

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.mcu.common.Resource
import com.mcu.data.repository.CountriesRepository
import com.mcu.data.repository.model.Country
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
class CountriesViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val repository = mockk<CountriesRepository>()
    private lateinit var viewModel: CountriesViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        // Setup default mock responses
        every { repository.getAllCountries() } returns flowOf(Resource.Loading())
        every { repository.searchCountries(any()) } returns flowOf(Resource.Loading())
        coEvery { repository.refreshCountries() } returns Resource.Success(Unit)

        viewModel = CountriesViewModel(repository)
    }

    @Test
    fun `successful countries loading updates state correctly`() = runTest(testDispatcher) {
        // Given
        val mockCountries = listOf(createMockCountry("US"), createMockCountry("CA"))
        every { repository.getAllCountries() } returns flowOf(
            Resource.Loading(),
            Resource.Success(mockCountries)
        )

        // When
        val viewModel = CountriesViewModel(repository)
        advanceUntilIdle()

        // Then
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `error loading countries updates state correctly`() = runTest(testDispatcher) {
        // Given
        val errorMessage = "Network error"
        every { repository.getAllCountries() } returns flowOf(
            Resource.Loading(),
            Resource.Error(errorMessage)
        )

        // When
        val viewModel = CountriesViewModel(repository)
        advanceUntilIdle()

        // Then
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.countries.isEmpty())
        //assertEquals(errorMessage, viewModel.uiState.value.error)
    }

    @Test
    fun `search query change triggers search`() = runTest(testDispatcher) {
        // Given
        val searchQuery = "United"
        val searchResults = listOf(createMockCountry("US"))
        every { repository.searchCountries(searchQuery) } returns flowOf(
            Resource.Success(searchResults)
        )

        // When
        viewModel.onSearchQueryChanged(searchQuery)
        advanceUntilIdle()

        // Then
        assertEquals(searchQuery, viewModel.searchQuery.value)
        assertEquals(1, viewModel.uiState.value.countries.size)
        verify { repository.searchCountries(searchQuery) }
    }

    @Test
    fun `empty search query loads all countries`() = runTest(testDispatcher) {
        // Given
        val allCountries = listOf(createMockCountry("US"), createMockCountry("CA"))
        every { repository.getAllCountries() } returns flowOf(Resource.Success(allCountries))

        // When
        viewModel.onSearchQueryChanged("")
        advanceUntilIdle()

        // Then
        assertEquals("", viewModel.searchQuery.value)
        verify { repository.getAllCountries() }
    }

    @Test
    fun `retry button triggers appropriate action based on search state`() = runTest(testDispatcher) {
        // Given - with search query
        val searchQuery = "Test"
        viewModel.onSearchQueryChanged(searchQuery)
        clearMocks(repository)
        every { repository.searchCountries(searchQuery) } returns flowOf(Resource.Success(emptyList()))

        // When
        viewModel.onRetryClicked()
        advanceUntilIdle()

        // Then
        verify { repository.searchCountries(searchQuery) }
    }

    @Test
    fun `refresh triggers repository refresh and reloads data`() = runTest(testDispatcher) {
        // Given
        val countries = listOf(createMockCountry("US"))
        coEvery { repository.refreshCountries() } returns Resource.Success(Unit)
        every { repository.getAllCountries() } returns flowOf(Resource.Success(countries))

        // When
        viewModel.onRefresh()
        advanceUntilIdle()

        // Then
        coVerify { repository.refreshCountries() }
        verify { repository.getAllCountries() }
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