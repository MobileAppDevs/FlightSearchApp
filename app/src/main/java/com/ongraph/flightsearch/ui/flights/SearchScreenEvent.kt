package com.ongraph.flightsearch.ui.flights

import com.ongraph.flightsearch.data.model.AirportItemDTO

sealed class SearchScreenEvent {
    data class OriginSelected(val airport: AirportItemDTO) : SearchScreenEvent()
    data class DestinationSelected(val airport: AirportItemDTO) : SearchScreenEvent()
    data class DateChanged(val date: String) : SearchScreenEvent()
    object SearchClicked : SearchScreenEvent()
}
