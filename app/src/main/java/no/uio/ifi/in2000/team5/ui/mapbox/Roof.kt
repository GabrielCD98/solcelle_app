package no.uio.ifi.in2000.team5.ui.mapbox

// TODO change all variable names to english
data class Roof(
    val fid: Int,
    val helningMean: Double,
    val retningMean: Double,
    val area: Double,
    val perimeter: Double,
    val egnethet: Double,
    val coordPairs: List<Pair<Double,Double>>,
    val panelCount: Int
    )




