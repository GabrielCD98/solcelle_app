 package no.uio.ifi.in2000.team5.model.energy
import kotlinx.serialization.Serializable

@Serializable
data class EnergyPriceEntry(
    val NOK_per_kWh: Double,
    val EUR_per_kWh: Double,
    val EXR: Double,
    val time_start: String,
    val time_end: String
)
// Map of codes for the enrgy price API
fun areaCodes(): Map<String,String> {
    val codes:Map<String,String> = mapOf("Oslo / Øst-Norge" to "NO1",
        "Kristiansand / Sør-Norge" to "NO2",
        "Trondheim / Midt-Norge" to "NO3",
        "Tromsø / Nord-Norge" to "NO4",
        "Bergen / Vest-Norge" to "NO5")
    return codes
}
fun housesPerArea(): Map<String,Int>  {
    val households: Map<String, Int> =mapOf(
        "NO1" to 12249+566249,
        "NO2" to 566249+147805,
        "NO3" to 238180,
        "NO4" to 117124+117363,
        "NO5" to 305112+123811
    )
    return households
}

