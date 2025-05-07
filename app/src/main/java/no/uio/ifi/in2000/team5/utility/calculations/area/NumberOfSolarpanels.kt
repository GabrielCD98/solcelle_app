package no.uio.ifi.in2000.team5.utility.calculations.area


import android.util.Log
import kotlin.math.*

object PanelCalculator {

    // Approximate projection of geographic coordinates (lon/lat) to a flat x/y plane in meters
    fun projectToMeters(lon: Double, lat: Double): Pair<Double, Double> {
        val R = 6_378_137.0 // Earth's radius in meters

        // Convert lon/lat (in degrees) to x/y (in meters)
        val x = Math.toRadians(lon) * R * cos(Math.toRadians(lat)) // x = easting
        val y = Math.toRadians(lat) * R                            // y = northing

        return x to y
    }

    // Estimate how many 1.7m² panels can fit inside a polygon
    fun estimatePanelsFromPolygon(coords: List<Pair<Double, Double>>): Int {
        // Need at least 3 points to form a polygon
        if (coords.size < 3) return 0

        // Convert each (lon, lat) to (x, y) in meters
        val projected = coords.map { (lon, lat) -> projectToMeters(lon, lat) }

        // Log each projected point for debugging
        projected.forEachIndexed { i, (x, y) ->
            Log.d("MKS", "Projected[$i]: x=$x, y=$y")
        }

        // Compute polygon area using the shoelace formula (with closing edge)
        val area = abs(
            projected.zipWithNext { a, b -> a.first * b.second - b.first * a.second }.sum() +
                    (projected.last().first * projected.first().second - projected.first().first * projected.last().second)
        ) / 2.0

        Log.d("MKS", "Calculated area: $area m²")

        // Estimate how many panels (each 1.7m²) fit inside the polygon
        return floor(area / (1.7 * 1.0)).toInt()
    }
}
