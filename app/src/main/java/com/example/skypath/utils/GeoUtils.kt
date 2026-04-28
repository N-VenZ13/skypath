package com.example.skypath.utils

import kotlin.math.*

object GeoUtils {

    // Model sederhana untuk koordinat
    data class Coordinate(val lat: Double, val lon: Double)

    /**
     * Menghitung titik tengah presisi antara dua koordinat GPS di permukaan bumi.
     */
    fun calculateMidpoint(start: Coordinate, end: Coordinate): Coordinate {
        val dLon = Math.toRadians(end.lon - start.lon)

        val lat1 = Math.toRadians(start.lat)
        val lat2 = Math.toRadians(end.lat)
        val lon1 = Math.toRadians(start.lon)

        val bx = cos(lat2) * cos(dLon)
        val by = cos(lat2) * sin(dLon)

        val midLat = atan2(
            sin(lat1) + sin(lat2),
            sqrt((cos(lat1) + bx) * (cos(lat1) + bx) + by * by)
        )
        val midLon = lon1 + atan2(by, cos(lat1) + bx)

        return Coordinate(
            lat = Math.toDegrees(midLat),
            lon = Math.toDegrees(midLon)
        )
    }

    fun calculateDistance(start: Coordinate, end: Coordinate): Double {
        val earthRadiusKm = 6371.0

        val dLat = Math.toRadians(end.lat - start.lat)
        val dLon = Math.toRadians(end.lon - start.lon)

        val lat1 = Math.toRadians(start.lat)
        val lat2 = Math.toRadians(end.lat)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                sin(dLon / 2) * sin(dLon / 2) * cos(lat1) * cos(lat2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadiusKm * c
    }

    /**
     * Menghitung estimasi waktu tempuh (dalam jam).
     * Asumsi kecepatan rata-rata motor di jalan raya/antar kota adalah 50 km/jam.
     */
    fun calculateEstimatedTime(distanceKm: Double, avgSpeedKmh: Double = 50.0): Double {
        return distanceKm / avgSpeedKmh
    }
}