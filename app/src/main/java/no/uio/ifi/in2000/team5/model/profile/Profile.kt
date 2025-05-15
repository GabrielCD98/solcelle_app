package no.uio.ifi.in2000.team5.model.profile
import no.uio.ifi.in2000.team5.model.solarPanel.SolarPanel
import no.uio.ifi.in2000.team5.model.roof.Roof

//A profile with a name, selected panel type, and the roofs the user has chosen
// (each with its area).

data class Profile(
    val name: String,
    val panelType: SolarPanel,
    val roofs: List<Roof>,
    val latitude: Double,
    val longitude: Double,
    val city: String = ""    // <-- fallback for gamle JSON-er
)