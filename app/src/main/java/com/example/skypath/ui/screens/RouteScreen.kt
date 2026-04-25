package com.example.skypath.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.skypath.ui.component.WeatherCard
import com.example.skypath.utils.GeoUtils

@Composable
fun RouteScreen(
    viewModel: RouteWeatherViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Testing (Jakarta -> Bandung, 3 Jam)
    val startPos = GeoUtils.Coordinate(-6.1751, 106.8272)
    val destPos = GeoUtils.Coordinate(-7.2504, 112.7688)
    val travelTime = 12.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "SkyPath AI 🌤️", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(text = "Mitigasi Rute Cerdas untuk Pemotor")

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.analyzeRouteWeather(startPos, destPos, travelTime) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isLoading && !uiState.isAiLoading
        ) {
            Text(if (uiState.isLoading) "Mengambil Data Satelit..." else "Mulai Analisis Rute")
        }

        // ------------------------------------


        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator()
        }

        uiState.errorMessage?.let { error ->
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }

        // Tampilkan 3 Kartu Cuaca
        if (uiState.originWeather != null && uiState.midWeather != null && uiState.destinationWeather != null) {
            WeatherCard(title = "📍 Titik Awal (Berangkat)", weatherData = uiState.originWeather!!)
            Spacer(modifier = Modifier.height(12.dp))
            WeatherCard(title = "🛣️ Titik Tengah (Perjalanan)", weatherData = uiState.midWeather!!)
            Spacer(modifier = Modifier.height(12.dp))
            WeatherCard(title = "🏁 Tujuan (Waktu Tiba)", weatherData = uiState.destinationWeather!!)

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(thickness = 2.dp) // Garis pembatas
            Spacer(modifier = Modifier.height(24.dp))

            // --- BAGIAN AI GEMINI ---
            if (uiState.isAiLoading) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "🧠 SkyPath AI sedang menganalisis keamanan rute...", style = MaterialTheme.typography.bodyMedium)
                }
            }

            uiState.aiBriefing?.let { briefing ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🤖 AI Trip Briefing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        // Teks hasil Gemini AI
                        Text(
                            text = briefing,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}