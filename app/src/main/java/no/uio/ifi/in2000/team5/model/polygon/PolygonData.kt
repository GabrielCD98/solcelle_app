package no.uio.ifi.in2000.team5.model.Polygon


data class PolygonData(
    val id: Int,
    val coordinates: List<Pair<Double, Double>>, // (lon, lat)
    val maxPanels: Int, // Max panels that physically fit
    var userPanels: Int // Number of panels the user wants to place (initially same as maxPanels)
)
