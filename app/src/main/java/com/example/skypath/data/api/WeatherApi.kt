package com.example.skypath.data.api

import com.example.skypath.data.model.GeocodingDTO
import com.example.skypath.data.model.WeatherResponseDTO
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {

    // Endpoint prakiraan cuaca per 3 jam
    @GET("data/2.5/forecast")
    suspend fun getRouteWeather(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric" // Wajib "metric" agar suhu langsung Celcius
    ): Response<WeatherResponseDTO>

    // Fitur baru: Mengubah nama kota menjadi koordinat
    @GET("geo/1.0/direct")
    suspend fun getCoordinatesByCity(
        @Query("q") cityName: String,
        @Query("limit") limit: Int = 1,
        @Query("appid") apiKey: String
    ): Response<List<GeocodingDTO>>

}