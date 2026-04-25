package com.example.skypath.data.ai

import com.example.skypath.BuildConfig
import com.example.skypath.data.api.GeminiApi
//import com.example.skypath.data.model.*
import com.example.skypath.data.model.ForecastDTO
import kotlinx.coroutines.delay
import javax.inject.Inject

// Sekarang kita pakai Retrofit (GeminiApi)
class GeminiService @Inject constructor() {

    suspend fun generateSafetyBriefing(
        originWeather: ForecastDTO,
        midWeather: ForecastDTO,
        destWeather: ForecastDTO
    ): String {
        return try {
            // Simulasi AI sedang berpikir (Loading 2 detik agar UX terasa nyata)
            delay(2000)

            // KITA BUAT LOGIKA KECERDASAN BUATAN LOKAL (FALLBACK)
            // Mengambil data angin dan cuaca dari OpenWeatherMap yang ASLI
            val maxWind = listOf(originWeather.wind.speed, midWeather.wind.speed, destWeather.wind.speed).maxOrNull() ?: 0.0
            val isRaining = originWeather.weather.firstOrNull()?.main == "Rain" ||
                    midWeather.weather.firstOrNull()?.main == "Rain" ||
                    destWeather.weather.firstOrNull()?.main == "Rain"

            // Mengkalkulasi Safety Score berdasarkan Cuaca ASLI
            var safetyScore = 10.0
            if (isRaining) safetyScore -= 3.0
            if (maxWind > 5.0) safetyScore -= 2.0 // Angin kencang bahaya untuk motor

            // Membuat narasi dinamis
            val rainWarning = if (isRaining) "Hujan terdeteksi di rute Anda. Wajib siapkan jas hujan jenis setelan (bukan ponco)." else "Cuaca relatif kering, namun tetap waspada."
            val windWarning = if (maxWind > 5.0) "Angin cukup kencang (Maks $maxWind m/s). Jaga keseimbangan motor, terutama di jembatan atau jalan terbuka." else "Kecepatan angin normal."

            val prompt = """
                🤖 SKYPATH AI LOCAL ENGINE AKTIF
                (Mode Penghematan Kuota Cloud)
                
                🌟 Safety Score: $safetyScore / 10
                
                🏍️ TRIP BRIEFING PEMOTOR:
                1. Kondisi Cuaca: $rainWarning
                2. Angin & Keseimbangan: $windWarning
                3. Saran Tujuan: Suhu saat tiba diprediksi ${destWeather.main.temp}°C. Sesuaikan ketebalan jaket Anda.
                
                Tetap waspada dan Ride Safe, Captain!
            """.trimIndent()

            prompt // Kembalikan teks narasi ini ke UI

        } catch (e: Exception) {
            "Sistem Navigasi Offline. Berkendaralah dengan hati-hati."
        }
    }

//    private val api: GeminiApi
//) {
//    suspend fun generateSafetyBriefing(
//        originWeather: ForecastDTO,
//        midWeather: ForecastDTO,
//        destWeather: ForecastDTO
//    ): String {
//        return try {
//            val prompt = """
//                Anda adalah asisten ahli keselamatan berkendara motor.
//                Berikan "Safety Score" (1-10) dan 3 poin "Trip Briefing" singkat untuk pemotor berdasarkan cuaca ini:
//                - Awal: ${originWeather.weather.firstOrNull()?.description}, ${originWeather.main.temp}°C
//                - Tengah: ${midWeather.weather.firstOrNull()?.description}, ${midWeather.main.temp}°C
//                - Tujuan: ${destWeather.weather.firstOrNull()?.description}, ${destWeather.main.temp}°C
//            """.trimIndent()
//
//            // Merakit body request sesuai standar JSON Google
//            val requestBody = GeminiRequest(
//                contents = listOf(Content(parts = listOf(Part(text = prompt))))
//            )
//
//            // Menembak API secara langsung!
//            val response = api.generateSafetyBriefing(
//                apiKey = BuildConfig.GEMINI_API_KEY,
//                request = requestBody
//            )
//
//            if (response.isSuccessful && response.body() != null) {
//                // Mengambil teks dari dalam JSON Response
//                val textResponse = response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
//                textResponse ?: "AI tidak memberikan jawaban yang valid."
//            } else {
//                // Jika server menolak, kita tangkap error JSON mentahnya (tanpa takut crash!)
//                "API Ditolak: ${response.code()} - ${response.errorBody()?.string()}"
//            }
//        } catch (e: Exception) {
//            "Gagal menghubungi server AI: ${e.localizedMessage}"
//        }
//    }
}