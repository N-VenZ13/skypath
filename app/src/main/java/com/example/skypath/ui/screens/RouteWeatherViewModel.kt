package com.example.skypath.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skypath.data.ai.GeminiService // Import Gemini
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
    private val geminiService: GeminiService // <-- 1. SUNTIKKAN GEMINI DI SINI
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun analyzeRouteWeather(origin: GeoUtils.Coordinate, destination: GeoUtils.Coordinate, travelTimeHours: Double) {
        viewModelScope.launch {
            // Reset state & set loading
            _uiState.update { it.copy(isLoading = true, aiBriefing = null, errorMessage = null) }

            val midpoint = GeoUtils.calculateMidpoint(origin, destination)
            val currentTimeMillis = System.currentTimeMillis()
            val travelTimeMillis = (travelTimeHours * 60 * 60 * 1000).toLong()

            val originEta = currentTimeMillis
            val midEta = currentTimeMillis + (travelTimeMillis / 2)
            val destinationEta = currentTimeMillis + travelTimeMillis

            // Parallel API Calls
            val originDeferred = async { repository.getRouteWeather(origin.lat, origin.lon) }
            val midDeferred = async { repository.getRouteWeather(midpoint.lat, midpoint.lon) }
            val destDeferred = async { repository.getRouteWeather(destination.lat, destination.lon) }

            val originResult = originDeferred.await()
            val midResult = midDeferred.await()
            val destResult = destDeferred.await()

            if (originResult is Resource.Success && midResult is Resource.Success && destResult is Resource.Success) {

                val originMatch = TimeUtils.getClosestForecast(originResult.data!!.forecastList, originEta)
                val midMatch = TimeUtils.getClosestForecast(midResult.data!!.forecastList, midEta)
                val destMatch = TimeUtils.getClosestForecast(destResult.data!!.forecastList, destinationEta)

                // 2. Tampilkan Data Cuaca & Beri Tanda AI Sedang Berpikir
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        originWeather = originMatch,
                        midWeather = midMatch,
                        destinationWeather = destMatch,
                        isAiLoading = true // <-- Nyalakan loading AI
                    )
                }

                // 3. Eksekusi Gemini AI di Background
                if (originMatch != null && midMatch != null && destMatch != null) {
                    val aiResponse = geminiService.generateSafetyBriefing(originMatch, midMatch, destMatch)

                    // Matikan loading AI dan masukkan hasilnya ke UI
                    _uiState.update {
                        it.copy(isAiLoading = false, aiBriefing = aiResponse)
                    }
                }

            } else {
                val errorMsg = originResult.message ?: midResult.message ?: destResult.message ?: "Gagal memuat rute."
                _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
            }
        }
    }

    // --- TAMBAHKAN FUNGSI DEBUG INI ---

}