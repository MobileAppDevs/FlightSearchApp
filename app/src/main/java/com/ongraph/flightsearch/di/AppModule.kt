package com.ongraph.flightsearch.di

import com.ongraph.flightsearch.data.remote.AirportService
import com.ongraph.flightsearch.data.remote.FlightService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    //private const val MOCK_API_BASE_URL = "https://mockapi.io/projects/68e910e1f2707e6128cd67c5/"
    private const val MOCK_API_BASE_URL = "https://68ec8e70eff9ad3b1402597b.mockapi.io/"
    private const val AIRPORT_API_BASE_URL = "https://api-cert.ezycommerce.sabre.com/"

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(loggingInterceptor: HttpLoggingInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }


    @FlightApi
    @Provides
    @Singleton
    fun provideFlightRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(MOCK_API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    // Airport API Retrofit
    @AirportApi
    @Provides
    @Singleton
    fun provideAirportRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(AIRPORT_API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideFlightService(@FlightApi retrofit: Retrofit): FlightService {
        return retrofit.create(FlightService::class.java)
    }


    @Provides
    @Singleton
    fun provideAirportService(@AirportApi retrofit: Retrofit): AirportService =
        retrofit.create(AirportService::class.java)
}