package com.example.skypath.data.model

import com.google.gson.annotations.SerializedName

// Response utama dari OpenWeatherMap
data class WeatherResponseDTO(
    @SerializedName("list") val forecastList: List<ForecastDTO>,
    @SerializedName("city") val city: CityDTO
)

// Data cuaca per 3 jam
data class ForecastDTO(
    @SerializedName("dt") val dt: Long, // Unix timestamp
    @SerializedName("main") val main: MainDTO,
    @SerializedName("weather") val weather: List<WeatherDTO>,
    @SerializedName("wind") val wind: WindDTO,
    @SerializedName("visibility") val visibility: Int, // Penting untuk safety riding (kabut/hujan lebat)
    @SerializedName("dt_txt") val dtTxt: String // Contoh: "2024-05-20 15:00:00" (Penting untuk mencocokkan waktu ETA)
)

data class MainDTO(
    @SerializedName("temp") val temp: Double, // Suhu (Celcius)
    @SerializedName("humidity") val humidity: Int
)

data class WeatherDTO(
    @SerializedName("main") val main: String, // Contoh: "Rain", "Clear", "Clouds"
    @SerializedName("description") val description: String,
    @SerializedName("icon") val icon: String
)

data class WindDTO(
    @SerializedName("speed") val speed: Double // Kecepatan angin (Meter/sec) -> Pengaruh ke stabilitas motor
)

data class CityDTO(
    @SerializedName("name") val name: String
)