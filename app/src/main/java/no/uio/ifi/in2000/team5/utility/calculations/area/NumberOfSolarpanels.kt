package no.uio.ifi.in2000.team5.utility.calculations.area

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor

/// This object contains methods to calculate the number of solar panels that can fit in a given polygon
object PanelCalculator {
    private const val PANEL_LENGTH = 1.7  // Panel length in meters
    private const val PANEL_WIDTH = 1.0   // Panel width in meters

    // Projects lon/lat into Cartesian meters using simplified equirectangular projection
    private fun projectToMeters(lon: Double, lat: Double): Pair<Double, Double> {
        val R = 6_378_137.0  // Earth's radius in meters
        val x = Math.toRadians(lon) * R * cos(Math.toRadians(lat))
        val y = Math.toRadians(lat) * R
        return x to y
    }

    // Estimate how many panels could theoretically fit based on polygon area
    fun estimatePanelsFromPolygon(coords: List<Pair<Double, Double>>): Int {
        if (coords.size < 3) return 0

        // Project coordinates
        val projected = coords.map { (lon, lat) -> projectToMeters(lon, lat) }

        val xs = projected.map { it.first }
        val ys = projected.map { it.second }
        val width = xs.maxOrNull()!! - xs.minOrNull()!!
        val length = ys.maxOrNull()!! - ys.minOrNull()!!

        // Check if any orientation can accommodate a full panel
        val canFitHorizontally = width >= PANEL_LENGTH && length >= PANEL_WIDTH
        val canFitVertically = width >= PANEL_WIDTH && length >= PANEL_LENGTH
        if (!canFitHorizontally && !canFitVertically) return 0

        // Calculate polygon area using the shoelace formula
        val area = abs(
            projected.zipWithNext { a, b -> a.first * b.second - b.first * a.second }.sum() +
                    (projected.last().first * projected.first().second - projected.first().first * projected.last().second)
        ) / 2.0

        // Estimate number of full panels based on total area
        return floor(area / (PANEL_LENGTH * PANEL_WIDTH)).toInt()
    }
}
