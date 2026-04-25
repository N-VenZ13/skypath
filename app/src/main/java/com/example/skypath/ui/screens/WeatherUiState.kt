package com.example.skypath.ui.screens

import com.example.skypath.data.model.ForecastDTO

// Menyimpan kondisi layar saat ini
data class WeatherUiState(
    val isLoading: Boolean = false,
    val originWeather: ForecastDTO? = null,
    val midWeather: ForecastDTO? = null,
    val destinationWeather: ForecastDTO? = null,
    val errorMessage: String? = null,

    // -- TAMBAHKAN DUA BARIS INI UNTUK AI --
    val isAiLoading: Boolean = false,
    val aiBriefing: String? = null
)