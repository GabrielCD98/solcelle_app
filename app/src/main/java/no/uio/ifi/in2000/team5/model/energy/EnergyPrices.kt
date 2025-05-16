package no.uio.ifi.in2000.team5.model.energy

import kotlinx.serialization.Serializable

@Serializable
data class EnergyPriceEntry(
    val kWhNOK: Double,
    val kWhEUR: Double,
    val exchangeRate: Double,
    val timeStart: String,
    val timeEnd: String
)

// Map of codes for the enrgy price API
fun areaCodes(): Map<String, String> {
    val codes: Map<String, String> = mapOf(
        "Oslo / Øst-Norge" to "NO1",
        "Kristiansand / Sør-Norge" to "NO2",
        "Trondheim / Midt-Norge" to "NO3",
        "Tromsø / Nord-Norge" to "NO4",
        "Bergen / Vest-Norge" to "NO5"
    )
    return codes
}
