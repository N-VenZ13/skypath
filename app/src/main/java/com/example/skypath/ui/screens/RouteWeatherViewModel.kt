package com.example.skypath.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skypath.data.ai.GeminiService
import com.example.skypath.domain.repository.WeatherRepository
import com.example.skypath.utils.GeoUtils
import com.example.skypath.utils.Resource
import com.example.skypath.utils.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RouteWeatherViewModel @Inject constructor(
    private val repository: WeatherRepository,
    private val geminiService: GeminiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun analyzeRouteByCity(originCity: String, destinationCity: String) {
        if (originCity.isBlank() || destinationCity.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Mohon isi kota asal dan tujuan.") }
            return
        }

        viewModelScope.launch {
            // 1. Reset state & tampilkan loading awal
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, aiBriefing = null,
                    originWeather = null, midWeather = null, destinationWeather = null)
            }

            // 2. Cari Koordinat Kota Asal & Tujuan secara paralel
            val originDeferred = async { repository.getCoordinates(originCity) }
            val destDeferred = async { repository.getCoordinates(destinationCity) }

            val originRes = originDeferred.await()
            val destRes = destDeferred.await()

            if (originRes is Resource.Success && destRes is Resource.Success) {
                val originCoords = originRes.data!!
                val destCoords = destRes.data!!

                // 3. Hitung Matematika Jarak, Waktu Tempuh, & Titik Tengah
                val distanceKm = GeoUtils.calculateDistance(originCoords, destCoords)
                val travelTimeHours = GeoUtils.calculateEstimatedTime(distanceKm)
                val midpoint = GeoUtils.calculateMidpoint(originCoords, destCoords)

                val currentTimeMillis = System.currentTimeMillis()
                val travelTimeMillis = (travelTimeHours * 60 * 60 * 1000).toLong()

                val originEta = currentTimeMillis
                val midEta = currentTimeMillis + (travelTimeMillis / 2)
                val destinationEta = currentTimeMillis + travelTimeMillis

                // 4. Cari Cuaca secara paralel
                val weatherOriginDef = async { repository.getRouteWeather(originCoords.lat, originCoords.lon) }
                val weatherMidDef = async { repository.getRouteWeather(midpoint.lat, midpoint.lon) }
                val weatherDestDef = async { repository.getRouteWeather(destCoords.lat, destCoords.lon) }

                val wOriginRes = weatherOriginDef.await()
                val wMidRes = weatherMidDef.await()
                val wDestRes = weatherDestDef.await()

                if (wOriginRes is Resource.Success && wMidRes is Resource.Success && wDestRes is Resource.Success) {
                    val originMatch = TimeUtils.getClosestForecast(wOriginRes.data!!.forecastList, originEta)
                    val midMatch = TimeUtils.getClosestForecast(wMidRes.data!!.forecastList, midEta)
                    val destMatch = TimeUtils.getClosestForecast(wDestRes.data!!.forecastList, destinationEta)
                    // FORMATTER JAM ASLI
                    val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())

                    // 5. Tampilkan Data Cuaca & Nyalakan AI Loading
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            originWeather = originMatch,
                            midWeather = midMatch,
                            destinationWeather = destMatch,

                            // MASUKKAN WAKTU ASLI KE STATE
                            exactOriginTime = formatter.format(java.util.Date(originEta)),
                            exactMidTime = formatter.format(java.util.Date(midEta)),
                            exactDestTime = formatter.format(java.util.Date(destinationEta)),

                            isAiLoading = true,
                            errorMessage = "Jarak: ${String.format("%.1f", distanceKm)} km | Estimasi: ${String.format("%.1f", travelTimeHours)} jam"
                        )
                    }

                    // 6. Eksekusi AI Keselamatan
                    if (originMatch != null && midMatch != null && destMatch != null) {
                        val aiResponse = geminiService.generateSafetyBriefing(originMatch, midMatch, destMatch)
                        _uiState.update { it.copy(isAiLoading = false, aiBriefing = aiResponse) }
                    }

                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Gagal mengambil data cuaca rute ini.") }
                }

            } else {
                val error = originRes.message ?: destRes.message ?: "Kota tidak ditemukan."
                _uiState.update { it.copy(isLoading = false, errorMessage = error) }
            }
        }
    }
}