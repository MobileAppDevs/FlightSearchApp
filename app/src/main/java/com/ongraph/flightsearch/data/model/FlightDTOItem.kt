package com.ongraph.flightsearch.data.model

data class FlightDTOItem(
    val flightID: Int,
    val arrivalDate: String,
    val departureDate: String,
    val departureTime: String,
    val arrivalTime: String,
    val destination: String,
    val id: String,
    val origin: String,
    val price: String,
)