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
}