package no.uio.ifi.in2000.team5.utility.calculations.area

import kotlin.math.*
import org.locationtech.jts.geom.*
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.Polygon
import org.locationtech.jts.simplify.TopologyPreservingSimplifier
import org.locationtech.jts.geom.util.GeometryFixer


object GridPanelFitter {
    private const val LEN = 1.7  // Panel length in meters
    private const val WID = 1.0  // Panel width in meters
    private val geomFactory = GeometryFactory()

    // Counts how many panels fit inside the polygon defined by longitude-latitude pairs
    fun countPanelsLonLat(coordsLonLat: List<Pair<Double, Double>>): Int {
        // Project all coordinates from lon-lat to flat meters using equirectangular approximation
        val projected = coordsLonLat.map { (lon, lat) ->
            val (x, y) = PanelCalculator.projectToMeters(lon, lat)
            Coordinate(x, y)
        }

        // Must have at least 3 points to form a valid polygon
        if (projected.size < 3) return 0

        // Construct polygon from projected coordinates
        val shell = geomFactory.createLinearRing(projected.toTypedArray())
        var poly: Polygon = geomFactory.createPolygon(shell)

        // Attempt to fix polygon if it's invalid
        if (!poly.isValid) {
            val simplified = TopologyPreservingSimplifier.simplify(poly, 0.00001)
            val fixed = GeometryFixer.fix(simplified)

            val fixedPoly = when (fixed) {
                is Polygon -> fixed
                is GeometryCollection -> {
                    (0 until fixed.numGeometries)
                        .map { fixed.getGeometryN(it) }
                        .filterIsInstance<Polygon>()
                        .maxByOrNull { it.area }
                }
                else -> null
            }

            if (fixedPoly == null || !fixedPoly.isValid) {
                // Skip grid count if polygon cannot be fixed
                return 0
            } else {
                poly = fixedPoly
            }
        }

        // Try both landscape and portrait orientations and return the better fit
        return maxOf(
            countInOrientation(poly, LEN, WID),   // landscape
            countInOrientation(poly, WID, LEN)    // portrait
        )
    }

    // Count panels that fit within a polygon for a given panel orientation
    private fun countInOrientation(poly: Polygon, len: Double, wid: Double): Int {
        val env = poly.envelopeInternal  // bounding box of the polygon
        val cols = ceil(env.width / len).toInt()
        val rows = ceil(env.height / wid).toInt()
        val originX = floor(env.minX / len) * len
        val originY = floor(env.minY / wid) * wid

        // Set stricter threshold for simple shapes (<= 4 corners)
        val threshold = if (poly.coordinates.size <= 5) 0.99 else 0.5

        var total = 0

        // Iterate over grid cells (potential panel placements)
        for (c in 0 until cols) {
            for (r in 0 until rows) {
                val x0 = originX + c * len
                val y0 = originY + r * wid

                // Create a rectangle representing the panel
                val panel = geomFactory.createPolygon(
                    arrayOf(
                        Coordinate(x0,         y0),
                        Coordinate(x0 + len,   y0),
                        Coordinate(x0 + len,   y0 + wid),
                        Coordinate(x0,         y0 + wid),
                        Coordinate(x0,         y0)
                    )
                )

                // Calculate overlap area
                val panelArea = panel.area
                val intersection = poly.intersection(panel)
                val intersectArea = intersection.area

                // Accept the panel if it overlaps sufficiently
                val match = intersectArea / panelArea >= threshold
                if (match) total++
            }
        }

        return total
    }
}

object PanelCalculator {
    private const val PANEL_LENGTH = 1.7  // Panel length in meters
    private const val PANEL_WIDTH = 1.0   // Panel width in meters

    // Projects lon/lat into Cartesian meters using simplified equirectangular projection
    fun projectToMeters(lon: Double, lat: Double): Pair<Double, Double> {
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
