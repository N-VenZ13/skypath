package com.example.skypath.utils

import com.example.skypath.data.model.ForecastDTO
import kotlin.math.abs

object TimeUtils {

    /**
     * Mencari data cuaca yang jamnya paling mendekati target ETA kita.
     * @param forecasts List data cuaca 5 hari (tiap 3 jam)
     * @param targetTimeMillis Waktu tiba (dalam Unix Milliseconds)
     */
    fun getClosestForecast(forecasts: List<ForecastDTO>, targetTimeMillis: Long): ForecastDTO? {
        if (forecasts.isEmpty()) return null

        // Mencari selisih waktu terkecil secara absolut
        return forecasts.minByOrNull { forecast ->
            // dt dari API adalah detik, kalikan 1000 untuk jadi Milliseconds
            val forecastTimeMillis = forecast.dt * 1000L
            abs(forecastTimeMillis - targetTimeMillis)
        }
    }
}