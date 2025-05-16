package no.uio.ifi.in2000.team5.model.location

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class AddressLocation(
    val placeID: Long,
    val licence: String,
    val osmType: String,
    val osmID: Long,
    val boundingBox: List<String>,
    val lat: String,
    val lon: String,
    val displayName: String,
    @SerialName("class") val classType: String,
    val type: String,
    val importance: Double
)

