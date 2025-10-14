package com.ongraph.flightsearch.ui.flights

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ongraph.flightsearch.data.model.AirportItemDTO
import com.ongraph.flightsearch.data.model.FlightSearchState
import com.ongraph.flightsearch.data.repository.FlightRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlightViewModel @Inject constructor(
    private val repository: FlightRepository,
) : ViewModel() {

    // UI Input States
    private val _airports = MutableStateFlow<List<AirportItemDTO>?>(null)
    val airports: StateFlow<List<AirportItemDTO>?> = _airports.asStateFlow()

    val selectedOrigin = MutableStateFlow<AirportItemDTO?>(null)
    val selectedDestination = MutableStateFlow<AirportItemDTO?>(null)

    @RequiresApi(Build.VERSION_CODES.O)
    val selectedDate = MutableStateFlow(
        java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    )

    private val _uiState = MutableStateFlow(FlightSearchState())
    val uiState: StateFlow<FlightSearchState> = _uiState.asStateFlow()


    init {
        loadAirports()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun onEvent(event: SearchScreenEvent) {
        when (event) {
            is SearchScreenEvent.OriginSelected -> handleOriginSelected(event.airport)
            is SearchScreenEvent.DestinationSelected -> selectedDestination.value = event.airport
            is SearchScreenEvent.DateChanged -> selectedDate.value = event.date
            is SearchScreenEvent.SearchClicked -> searchFlights()
        }
    }

    private fun loadAirports() {
        viewModelScope.launch {
            try {
                val airportList = repository.getAirports()
                _airports.value = airportList.airports
            } catch (e: Exception) {
                e.message
                // Handle airport loading error
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun searchFlights() {
        val origin = selectedOrigin.value?.code ?: return
        val destination = selectedDestination.value?.code ?: return
        val date = selectedDate.value

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val flights = repository.searchFlights(origin, destination, date)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        flights = flights,
                        error = if (flights.isEmpty()) "No flights found." else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        flights = emptyList(),
                        error = "Network Error, Please check your connection."
                    )
                }
            }
        }
    }

    private fun handleOriginSelected(airport: AirportItemDTO) {
        selectedOrigin.value = airport
        selectedDestination.value = null // Reset destination on origin change
    }
}
