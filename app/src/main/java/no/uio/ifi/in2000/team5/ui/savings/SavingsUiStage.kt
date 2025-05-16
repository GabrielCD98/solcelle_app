package no.uio.ifi.in2000.team5.ui.savings

data class SavingsUiState(
    val annualProductionKwh: Double = 0.0,
    val monthlySavings: Double = 0.0,
    val annualSavings: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null
)