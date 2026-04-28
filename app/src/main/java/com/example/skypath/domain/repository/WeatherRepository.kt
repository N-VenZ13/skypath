package com.example.skypath.domain.repository

import com.example.skypath.data.model.WeatherResponseDTO
import com.example.skypath.utils.GeoUtils
import com.example.skypath.utils.Resource

interface WeatherRepository {
    suspend fun getRouteWeather(lat: Double, lon: Double): Resource<WeatherResponseDTO>

    // TAMBAHKAN INI:
    suspend fun getCoordinates(cityName: String): Resource<GeoUtils.Coordinate>
}

