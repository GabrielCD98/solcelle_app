package no.uio.ifi.in2000.team5.model.Profile
import no.uio.ifi.in2000.team5.ui.mapbox.Roof
import no.uio.ifi.in2000.team5.model.SolarPanel.SolarPanel

/**
 * En profil med navn, valgt paneltype, og de takflatene
 * brukeren har plukket (hver med sitt areal).
 */

data class Profile(
    val name: String,
    val panelType: SolarPanel,
    val roofs: List<Roof>,
    val latitude: Double,
    val longitude: Double,
)