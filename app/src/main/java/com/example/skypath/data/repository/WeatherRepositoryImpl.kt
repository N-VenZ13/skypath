package com.example.skypath.data.repository

import android.util.Log
import com.example.skypath.BuildConfig
import com.example.skypath.data.api.WeatherApi
import com.example.skypath.data.model.WeatherResponseDTO
import com.example.skypath.domain.repository.WeatherRepository
import com.example.skypath.utils.Resource
import retrofit2.HttpException
import java.io.IOException
import com.example.skypath.utils.GeoUtils

class WeatherRepositoryImpl(
    private val api: WeatherApi
) : WeatherRepository {

    override suspend fun getRouteWeather(lat: Double, lon: Double): Resource<WeatherResponseDTO> {
        return try {
            // Memanggil API OpenWeather
            val response = api.getRouteWeather(
                lat = lat,
                lon = lon,
                apiKey = BuildConfig.WEATHER_API_KEY
            )

            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else if (response.code() == 429) {
                // Sangat penting untuk Free Tier API
                Resource.Error("Batas penggunaan API tercapai. Tunggu beberapa saat.")
            } else {
                Resource.Error("Terjadi kesalahan server: ${response.message()}")
            }

        } catch (e: HttpException) {
            Resource.Error("Gagal terhubung ke server cuaca.")
        } catch (e: IOException) {
            Resource.Error("Koneksi terputus. Periksa internet Anda.")
        } catch (e: Exception) {
            Log.e("WeatherRepo", "Unknown Error: ${e.localizedMessage}")
            Resource.Error("Terjadi kesalahan sistem: ${e.localizedMessage}")
        }
    }

    // TAMBAHKAN FUNGSI INI DI BAWAHNYA:
    override suspend fun getCoordinates(cityName: String): Resource<GeoUtils.Coordinate> {
        return try {
            val response = api.getCoordinatesByCity(
                cityName = "$cityName,ID", // Fokus cari di Indonesia
                apiKey = BuildConfig.WEATHER_API_KEY
            )

            val body = response.body()
            if (response.isSuccessful && !body.isNullOrEmpty()) {
                val location = body.first()
                Resource.Success(GeoUtils.Coordinate(location.lat, location.lon))
            } else {
                Resource.Error("Kota '$cityName' tidak ditemukan.")
            }
        } catch (e: Exception) {
            Resource.Error("Gagal mencari lokasi: ${e.localizedMessage}")
        }
    }
}