package com.example.skypath.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.skypath.data.model.ForecastDTO

@Composable
fun WeatherCard(
    title: String,
    weatherData: ForecastDTO,
    exactTime: String, // <-- TAMBAHKAN PARAMETER INI
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Load Icon Cuaca dari OpenWeather
                val iconUrl = "https://openweathermap.org/img/wn/${weatherData.weather.firstOrNull()?.icon}@2x.png"
                AsyncImage(
                    model = iconUrl,
                    contentDescription = "Weather Icon",
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "${weatherData.main.temp} °C",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = weatherData.weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "-",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Kecepatan Angin: ${weatherData.wind.speed} m/s", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Jarak Pandang: ${weatherData.visibility / 1000} km", style = MaterialTheme.typography.bodyMedium)

            // --- UBAH BAGIAN PALING BAWAH INI ---
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = "⏱️ Estimasi Tiba: Jam $exactTime",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "(Mencocokkan data satelit terdekat: ${weatherData.dtTxt})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}