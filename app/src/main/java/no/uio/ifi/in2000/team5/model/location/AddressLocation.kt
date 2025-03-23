    
package no.uio.ifi.in2000.team5.model.location

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class AddressLocation(
    val place_id: Long,
    val licence: String,
    val osm_type: String,
    val osm_id: Long,
    val boundingbox: List<String>,
    val lat: String,
    val lon: String,
    val display_name: String,
    @SerialName("class") val classType: String,
    val type: String,
    val importance: Double
)

