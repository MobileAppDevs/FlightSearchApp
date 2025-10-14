package com.ongraph.flightsearch.data.model

data class Airport(
    val airports: List<AirportItemDTO>,
)

data class AirportItemDTO(
    val name: String,
    val code: String,
    val currency: String,
    val countryCode: String,
    val restrictedOnDeparture: Boolean,
    val restrictedOnDestination: Boolean,
)