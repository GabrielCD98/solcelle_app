package no.uio.ifi.in2000.team5.model.solarPanel

/**
 * Supported module types with their key specs.
 *
 * @param efficiency   Module efficiency at STC (P_STC ÷ [1000 W/m² × area]).
 * @param gamma        Power temperature coefficient (e.g. -0.003 = -0.3%/°C).
 * @param tref         Reference temperature in °C (NOCT or similar).
 */

enum class SolarPanelTypes(
    val efficiency: Double,
    val gamma: Double,
    val tref: Double
) {
    FU_410M(efficiency = 410.0 / (1000.0 * 1.7), gamma = -0.003, tref = 308.0),
    FU_420M(efficiency = 420.0 / (1000.0 * 1.7), gamma = -0.003, tref = 316.0);


}
