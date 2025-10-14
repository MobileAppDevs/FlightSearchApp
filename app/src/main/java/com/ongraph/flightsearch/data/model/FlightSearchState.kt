package com.ongraph.flightsearch.data.model

data class FlightSearchState(
    val isLoading: Boolean = false,
    val flights: List<FlightDTOItem> = emptyList(),
    val error: String? = null,
)
