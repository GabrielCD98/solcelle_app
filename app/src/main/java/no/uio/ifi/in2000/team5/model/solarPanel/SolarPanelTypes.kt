package no.uio.ifi.in2000.team5.model.solarPanel

// Supported module types with their key specs.
//
// efficiency   Module efficiency at STC (P_STC ÷ [1000 W/m² × area]).
// gamma        Power temperature coefficient (e.g. -0.003 = -0.3%/°C).
// tRef         Reference temperature in °C (NOCT or similar).

enum class SolarPanelTypes {
    FU_410M,
    FU_420M
}
