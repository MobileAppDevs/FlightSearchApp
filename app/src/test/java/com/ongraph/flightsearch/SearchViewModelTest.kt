package com.ongraph.flightsearch

import com.ongraph.flightsearch.data.model.Airport
import com.ongraph.flightsearch.data.model.AirportItemDTO
import com.ongraph.flightsearch.data.model.FlightDTOItem
import com.ongraph.flightsearch.data.repository.FlightRepository
import com.ongraph.flightsearch.ui.flights.FlightViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class SearchViewModelTest {

    private val repository = mock<FlightRepository>()
    private lateinit var viewModel: FlightViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = FlightViewModel(repository)
    }

    @Test
    fun `initial state loads airports`() = runTest(testDispatcher) {
        val airportsList = listOf(AirportItemDTO("Test Airport", "TST", "USD", "USA", false, false))
        whenever(repository.getAirports()).thenReturn(Airport(airportsList))

        viewModel = FlightViewModel(repository)
        advanceUntilIdle()

        assertThat(viewModel.airports.value).isEqualTo(airportsList)
    }

    @Test
    fun `searchFlights updates uiState correctly`() = runTest(testDispatcher) {
        val flights = listOf(
            FlightDTOItem(
                1,
                "2026-01-15",
                "2026-01-15",
                departureTime = "9:00 AM",
                arrivalTime = "1:00 M",
                "RMS",
                "1",
                "BWI",
                "200"
            )
        )
        whenever(repository.searchFlights(any(), any(), any())).thenReturn(flights)

        viewModel.selectedOrigin.value =
            AirportItemDTO("Test Airport", "BWI", "USD", "USA", false, false)
        viewModel.selectedDestination.value =
            AirportItemDTO("Destination", "RMS", "USD", "USA", false, false)

        viewModel.searchFlights()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.flights).isEqualTo(flights)
        assertThat(viewModel.uiState.value.isLoading).isFalse()
        assertThat(viewModel.uiState.value.error).isNull()
    }

    @Test
    fun `searchFlights sets error when no flights`() = runTest(testDispatcher) {
        whenever(repository.searchFlights(any(), any(), any())).thenReturn(emptyList())

        viewModel.selectedOrigin.value =
            AirportItemDTO("Test Airport", "BWI", "USD", "USA", false, false)
        viewModel.selectedDestination.value =
            AirportItemDTO("Destination", "RMS", "USD", "USA", false, false)

        viewModel.searchFlights()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.flights).isEmpty()
        assertThat(viewModel.uiState.value.error).isEqualTo("No flights found.")
    }

    @After
    fun tearDown() {
        // Reset Main dispatcher after test
        Dispatchers.resetMain()
    }
}
