// no.uio.ifi.in2000.team5.ui.savings.SavingsViewModel.kt
package no.uio.ifi.in2000.team5.ui.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team5.data.repository.SavingsRepository
import no.uio.ifi.in2000.team5.ui.SavingsUiState


class SavingsViewModel(
    private val repo: SavingsRepository = SavingsRepository()
) : ViewModel() {

    fun resetSavings() {
        _uiState.value = SavingsUiState(
            annualProductionKwh = 0.0,
            monthlySavings      = 0.0,
            annualSavings       = 0.0,
            isLoading           = true,
            error               = null
        )
    }

    // 1) Declare your backing stateflow
    private val _uiState = MutableStateFlow(SavingsUiState())

    // 2) Expose it as an immutable StateFlow
    val uiState: StateFlow<SavingsUiState> = _uiState.asStateFlow()

    /**
     * Kjør beregningen. Oppdaterer uiState med:
     * - produksjonsinput
     * - månedlig og årlig sparing
     */
    fun computeSavings(place: String, annualProductionKwh: Double) {
        // mark loading

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            annualProductionKwh = annualProductionKwh,
            error = null
        )

        viewModelScope.launch {
            try {
                val savings = repo.calculateSavings(place, annualProductionKwh)
                _uiState.value = _uiState.value.copy(
                    monthlySavings = savings.monthly,
                    annualSavings  = savings.annual,
                    isLoading      = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error     = e.localizedMessage,
                    isLoading = false
                )
            }
        }
    }
}