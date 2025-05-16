package no.uio.ifi.in2000.team5.ui.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team5.data.repository.SavingsRepository

// This ViewModel is responsible for managing the UI-related data for the Savings screen.
class SavingsViewModel(
    private val repo: SavingsRepository = SavingsRepository()
) : ViewModel() {

    // Declare your backing stateflow
    private val _uiState = MutableStateFlow(SavingsUiState())

    // Expose it as an immutable StateFlow
    val uiState: StateFlow<SavingsUiState> = _uiState.asStateFlow()

    // Run calculation. Updates uiState with:
    // - production input
    // - monthly and annual savings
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
