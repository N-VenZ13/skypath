package com.example.skypath.ui.screens

import com.example.skypath.data.model.ForecastDTO

// Menyimpan kondisi layar saat ini
data class WeatherUiState(
    val isLoading: Boolean = false,
    val originWeather: ForecastDTO? = null,
    val midWeather: ForecastDTO? = null,
    val destinationWeather: ForecastDTO? = null,

    // --- TAMBAHKAN 3 BARIS INI ---
    val exactOriginTime: String = "",
    val exactMidTime: String = "",
    val exactDestTime: String = "",
    // ----------------------------

    val errorMessage: String? = null,
    val isAiLoading: Boolean = false,
    val aiBriefing: String? = null
)