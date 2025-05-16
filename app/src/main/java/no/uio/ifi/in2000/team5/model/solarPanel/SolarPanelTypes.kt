package no.uio.ifi.in2000.team5.model.solarPanel

/**
 * Supported module types with their key specs.
 *
 * @param efficiency   Module efficiency at STC (P_STC ÷ [1000 W/m² × area]).
 * @param gamma        Power temperature coefficient (e.g. -0.003 = -0.3%/°C).
 * @param Tref         Reference temperature in °C (NOCT or similar).
 */

enum class SolarPanelTypes(
    val efficiency: Double,
    val gamma: Double,
    val Tref: Double
) {
    FU_410M(efficiency = 410.0 / (1000.0 * 1.7), gamma = -0.003, Tref = 308.0),
    FU_415M(efficiency = 415.0 / (1000.0 * 1.7), gamma = -0.003, Tref = 312.0),
    FU_420M(efficiency = 420.0 / (1000.0 * 1.7), gamma = -0.003, Tref = 316.0),
    FU_425M(efficiency = 425.0 / (1000.0 * 1.7), gamma = -0.003, Tref = 320.0),
    LR5_54HTB_415M(efficiency = 415.0 / (1000.0 * 1.72), gamma = -0.003, Tref = 310.0),
    LR5_54HTB_420M(efficiency = 420.0 / (1000.0 * 1.72), gamma = -0.003, Tref = 314.0),
    LR5_54HTB_425M(efficiency = 425.0 / (1000.0 * 1.72), gamma = -0.003, Tref = 318.0),
    LR5_54HTB_430M(efficiency = 430.0 / (1000.0 * 1.72), gamma = -0.003, Tref = 321.0),
    LR5_54HTB_435M(efficiency = 435.0 / (1000.0 * 1.72), gamma = -0.003, Tref = 325.0);


    fun toSolarPanel(area: Double): SolarPanel =
        SolarPanel(
            name  = name,
            area  = area,
            efficiency = efficiency,
            gamma      = gamma,
            Tref       = Tref
        )
}
