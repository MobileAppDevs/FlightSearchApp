package com.ongraph.flightsearch.data.repository

import com.google.gson.Gson
import com.ongraph.flightsearch.data.model.Airport
import com.ongraph.flightsearch.data.model.FlightDTOItem
import com.ongraph.flightsearch.data.remote.AirportService
import com.ongraph.flightsearch.data.remote.FlightService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.set
import kotlin.collections.toList
import kotlin.jvm.java
import kotlin.text.isNullOrEmpty

typealias FlightCache = ConcurrentHashMap<String, Pair<List<FlightDTOItem>, Long>>

@Singleton
class FlightRepository @Inject constructor(
    private val flightService: FlightService,
    private val airportService: AirportService,
) {
    private val flightCache: FlightCache = ConcurrentHashMap()
    private val cacheDurationInMillis = 3 * 60 * 1000L // 3 minutes

    suspend fun getAirports(): Airport = withContext(Dispatchers.IO) {

        return@withContext airportService.getAirports()
    }

    suspend fun searchFlights(
        origin: String,
        destination: String,
        date: String,
    ): List<FlightDTOItem> = withContext(Dispatchers.IO) {
        val cacheKey = "$origin-$destination-$date"
        val cachedEntry = flightCache[cacheKey]
        val currentTime = System.currentTimeMillis()

        //Check Cache
        if (cachedEntry != null && (currentTime - cachedEntry.second) < cacheDurationInMillis) {
            println("LOG: Using cached results for $cacheKey")
            return@withContext cachedEntry.first
        }

        try {
            val response = flightService.searchFlights(origin, destination, date)
            if (response.isSuccessful) {
                val bodyString = response.body()?.string()
                if (!bodyString.isNullOrEmpty()) {
                    val flights =
                        Gson().fromJson(bodyString, Array<FlightDTOItem>::class.java).toList()
                    flightCache[cacheKey] = Pair(flights, currentTime)
                    return@withContext flights
                } else {
                    println("LOG: Empty body returned")
                    return@withContext emptyList()
                }
            } else {
                println("ERROR: API returned ${response.code()}")
                return@withContext emptyList()
            }
        } catch (e: Exception) {
            println("ERROR: Flight search failed: ${e.message}")
            return@withContext emptyList()
        }
    }

}
