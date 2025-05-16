package no.uio.ifi.in2000.team5.model.roof

data class Roof(
    val fid: Int, // unique id for roof
    val slopeMean: Double, // slope of roof
    val directionMean: Double, // direction of roof
    val area: Double, // area of polygon(roof)
    val perimeter: Double,
    val suitability: Double, // suitability for solar panels
    val coordPairs: List<Pair<Double,Double>>, // list of coordinates for polygon
    val panelCount: Int, // number of panels selected on the roof
    val panelMaxCount: Int, // max number of panels that fit the roof

    //slope in radians
    val slopeRad: Double,
    //azimuth in radians
    val azimuthRad: Double,
    //normal vector for roof plane
    val normalX: Double,
    val normalY: Double,
    val normalZ: Double,
)




