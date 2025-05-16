package no.uio.ifi.in2000.team5.ui.search


// used to store information about the selected location
data class LocationInfo(
    val addressName: String,
    val latitude: Double,
    val longitude: Double,
    val city: String,
    val postalCode: String
)