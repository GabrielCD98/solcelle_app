// no.uio.ifi.in2000.team5.ui.SavingsViewModel.kt
package no.uio.ifi.in2000.team5.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team5.data.savings.SavingsRepository


class SavingsViewModel(
    private val repo: SavingsRepository = SavingsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavingsUiState())
    val uiState: StateFlow<SavingsUiState> = _uiState.asStateFlow()

    /**
     * Kjør beregningen. Oppdaterer uiState med:
     * - produksjonsinput
     * - månedlig og årlig sparing
     */
    fun computeSavings(annualProductionKwh: Double) {
        // Oppdater loading‐state og input
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            annualProductionKwh = annualProductionKwh,
            error = null
        )

        viewModelScope.launch {
            try {
                val savings = repo.calculateSavings(annualProductionKwh)
                _uiState.value = _uiState.value.copy(
                    monthlySavings = savings.monthly,
                    annualSavings = savings.annual,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.localizedMessage,
                    isLoading = false
                )
            }
        }
    }
}
