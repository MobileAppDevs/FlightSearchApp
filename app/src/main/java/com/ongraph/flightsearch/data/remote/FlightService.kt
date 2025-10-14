package com.ongraph.flightsearch.data.remote

import com.ongraph.flightsearch.data.model.Airport
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface AirportService {
    @GET("api/v1/Airport/OriginsWithConnections/en-us")
    suspend fun getAirports(
        @Header("Tenant-Identifier") tenantIdentifier: String = "9d7d6eeb25cd6083e0df323a0fff258e59398a702fac09131275b6b1911e202d",
    ): Airport
}

interface FlightService {
    @GET("flights")
    suspend fun searchFlights(
        @Query("origin") origin: String,
        @Query("destination") destination: String,
        @Query("arrivalDate") date: String,
    ): Response<ResponseBody>
}