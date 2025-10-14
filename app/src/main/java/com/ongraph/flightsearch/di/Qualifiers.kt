package com.ongraph.flightsearch.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class FlightApi

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AirportApi
