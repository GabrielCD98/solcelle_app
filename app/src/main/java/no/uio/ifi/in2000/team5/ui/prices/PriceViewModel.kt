

package no.uio.ifi.in2000.team5.ui.prices

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.update
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team5.data.prices.EnergyDataRepo
import no.uio.ifi.in2000.team5.data.prices.PriceDataSource

data class PriceUIState(
    val years: Int = 0,
    val solarKvm: Double = 50.0 //placeholder
)
class PriceViewModel: ViewModel() {
    private val repo = EnergyDataRepo()
    private val _uiState = MutableStateFlow(PriceUIState())
    val uiState: StateFlow<PriceUIState> = _uiState.asStateFlow()
    var initialised = false
    fun getSavings(place: String,kvm:Double) {
        viewModelScope.launch(Dispatchers.IO) {
            if (initialised) {
                return@launch
            }
            try {
                val res= repo.savingsForNYears(place,kvm)
                _uiState.update { it.copy(years = res) }

            } catch (e:Exception){
                Log.e("PriceViewModel","Error getting data")
            }
        }
        initialised = false
    }
}




