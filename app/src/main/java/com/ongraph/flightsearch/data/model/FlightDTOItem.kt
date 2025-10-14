package com.ongraph.flightsearch.data.model

data class FlightDTOItem(
    val flightID: Int,
    val arrival: String,
    val departure: String,
    val destination: String,
    val id: String,
    val origin: String,
    val price: String,
)