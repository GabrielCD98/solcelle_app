package no.uio.ifi.in2000.team5.model.sun

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The elevation of the sun's disc center, serialized with the name "disc_centre_elevation" to later calculate the zenit angle
@Serializable
class SunPosition {
    @SerialName("disc_centre_elevation")
    val elevation: Double = 0.0
}