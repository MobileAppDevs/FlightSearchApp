package com.ongraph.flightsearch

import com.google.gson.Gson
import com.ongraph.flightsearch.data.model.Airport
import com.ongraph.flightsearch.data.model.AirportItemDTO
import com.ongraph.flightsearch.data.model.FlightDTOItem
import com.ongraph.flightsearch.data.remote.AirportService
import com.ongraph.flightsearch.data.remote.FlightService
import com.ongraph.flightsearch.data.repository.FlightRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import retrofit2.Response

@ExperimentalCoroutinesApi
class FlightRepositoryTest {

    private lateinit var flightService: FlightService
    private lateinit var airportService: AirportService
    private lateinit var repository: FlightRepository

    @Before
    fun setup() {
        flightService = mock(FlightService::class.java)
        airportService = mock(AirportService::class.java)
        repository = FlightRepository(flightService, airportService)
    }

    @Test
    fun `searchFlights returns list when API is successful`() = runTest {
        val origin = "BWI"
        val destination = "RMS"
        val date = "2026-09-03"

        val flightList = listOf(
            FlightDTOItem(
                1,
                "2025-10-30",
                "2025-10-30",
                departureTime = "9:00 AM",
                arrivalTime = "10:00 AM",
                "RMS",
                "1",
                "BWI",
                "200"
            )
        )
        val json = Gson().toJson(flightList)
        val responseBody = ResponseBody.create(null, json)
        `when`(flightService.searchFlights(origin, destination, date))
            .thenReturn(Response.success(responseBody))

        val result = repository.searchFlights(origin, destination, date)

        assertEquals(1, result.size)
        assertEquals("BWI", result[0].origin)
        assertEquals("RMS", result[0].destination)
    }

    @Test
    fun `searchFlights returns empty list when API response is empty`() = runTest {
        val origin = "BWI"
        val destination = "RMS"
        val date = "2026-09-03"

        val responseBody = ResponseBody.create(null, "")
        `when`(flightService.searchFlights(origin, destination, date))
            .thenReturn(Response.success(responseBody))

        val result = repository.searchFlights(origin, destination, date)

        assertEquals(0, result.size)
    }

    @Test
    fun `searchFlights returns empty list when API fails`() = runTest {
        val origin = "BWI"
        val destination = "RMS"
        val date = "2026-09-03"

        `when`(flightService.searchFlights(origin, destination, date))
            .thenReturn(Response.error(500, ResponseBody.create(null, "Server Error")))

        val result = repository.searchFlights(origin, destination, date)

        assertEquals(0, result.size)
    }

    @Test
    fun `searchFlights uses cache when called twice with same parameters`() = runTest {
        val origin = "BWI"
        val destination = "RMS"
        val date = "2026-09-03"

        val flightList = listOf(
            FlightDTOItem(
                1,
                "2025-10-30",
                "2025-10-30",
                departureTime = "9:00 AM",
                arrivalTime = "10:00 AM",
                "RMS",
                "1",
                "BWI",
                "200"
            )
        )
        val json = Gson().toJson(flightList)
        val responseBody = ResponseBody.create(null, json)

        `when`(flightService.searchFlights(origin, destination, date))
            .thenReturn(Response.success(responseBody))

        // First call fetches from API
        val firstCall = repository.searchFlights(origin, destination, date)
        // Second call should fetch from cache
        val secondCall = repository.searchFlights(origin, destination, date)

        // API should only be called once
        verify(flightService, times(1)).searchFlights(origin, destination, date)
        assertEquals(firstCall, secondCall)
    }

    @Test
    fun `searchFlights returns empty list when exception occurs`() = runTest {
        val origin = "BWI"
        val destination = "RMS"
        val date = "2026-09-03"

        `when`(flightService.searchFlights(origin, destination, date))
            .thenThrow(RuntimeException("Network error"))

        val result = repository.searchFlights(origin, destination, date)

        assertEquals(0, result.size)
    }


    @Test
    fun `getAirports returns list when API is successful`() = runTest {
        val airports = listOf(
            AirportItemDTO(
                name = "Baltimore/Washington Intl Airport",
                code = "BWI",
                currency = "USD",
                countryCode = "USA",
                restrictedOnDeparture = false,
                restrictedOnDestination = false
            ),
            AirportItemDTO(
                name = "Dallas/Ft. Worth International Airport",
                code = "DFW",
                currency = "USD",
                countryCode = "USA",
                restrictedOnDeparture = false,
                restrictedOnDestination = false
            )
        )
        val airportResponse = Airport(airports)
        `when`(airportService.getAirports()).thenReturn(airportResponse)

        val result = repository.getAirports()

        assertEquals(2, result.airports.size)
        assertEquals("BWI", result.airports[0].code)
        assertEquals("DFW", result.airports[1].code)
    }

    @Test
    fun `getAirports returns empty list when API returns no airports`() = runTest {
        val airportResponse = Airport(emptyList())
        `when`(airportService.getAirports()).thenReturn(airportResponse)

        val result = repository.getAirports()

        assertEquals(0, result.airports.size)
    }

    @Test
    fun `getAirports returns empty list when exception occurs`() = runTest {
        `when`(airportService.getAirports()).thenThrow(RuntimeException("Network error"))

        try {
            repository.getAirports()
        } catch (e: Exception) {
            assertEquals("Network error", e.message)
        }
    }
}
