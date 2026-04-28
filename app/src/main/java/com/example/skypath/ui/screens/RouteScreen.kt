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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteScreen(
    viewModel: RouteWeatherViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // State untuk menyimpan ketikan user di kotak teks
    var originCity by remember { mutableStateOf("") }
    var destinationCity by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "SkyPath AI 🌤️", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(text = "Prediksi Cuaca Rute Pemotor")

        Spacer(modifier = Modifier.height(24.dp))

        // --- FORM INPUT KOTA ---
        OutlinedTextField(
            value = originCity,
            onValueChange = { originCity = it },
            label = { Text("Kota Asal (Contoh: Jakarta)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = destinationCity,
            onValueChange = { destinationCity = it },
            label = { Text("Kota Tujuan (Contoh: Bandung)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            // Memanggil fungsi ViewModel yang baru dengan teks dari kotak input
            onClick = { viewModel.analyzeRouteByCity(originCity, destinationCity) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isLoading && !uiState.isAiLoading && originCity.isNotBlank() && destinationCity.isNotBlank()
        ) {
            Text(if (uiState.isLoading) "Mencari Rute..." else "Analisis Rute")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator()
        }

        // Menampilkan Error ATAU Info Jarak (Kita akali variabel errorMessage)
        uiState.errorMessage?.let { msg ->
            Text(
                text = msg,
                color = if (msg.contains("Jarak")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // --- TAMPILAN KARTU CUACA & AI (SAMA SEPERTI SEBELUMNYA) ---
        if (uiState.originWeather != null && uiState.midWeather != null && uiState.destinationWeather != null) {
            // Kartu 1: Asal
            WeatherCard(
                title = "📍 Titik Awal ($originCity) - Berangkat",
                weatherData = uiState.originWeather!!,
                exactTime = uiState.exactOriginTime // <-- TAMBAHKAN INI
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Kartu 2: Tengah
            WeatherCard(
                title = "🛣️ Titik Tengah (Perjalanan)",
                weatherData = uiState.midWeather!!,
                exactTime = uiState.exactMidTime // <-- TAMBAHKAN INI
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Kartu 3: Tujuan
            WeatherCard(
                title = "🏁 Tujuan ($destinationCity) - Tiba",
                weatherData = uiState.destinationWeather!!,
                exactTime = uiState.exactDestTime // <-- TAMBAHKAN INI
            )

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(thickness = 2.dp)
            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.isAiLoading) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "🧠 SkyPath AI sedang menghitung...", style = MaterialTheme.typography.bodyMedium)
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
                        Text(text = briefing, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}