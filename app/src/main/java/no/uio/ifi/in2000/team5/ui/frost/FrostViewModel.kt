package no.uio.ifi.in2000.team5.ui.frost

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team5.data.avarages.MonthlyData
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource
import no.uio.ifi.in2000.team5.data.frost.FrostRepo
import no.uio.ifi.in2000.team5.data.metWeather.metWeatherRepo
import no.uio.ifi.in2000.team5.model.FrostLocation.TSeries
import no.uio.ifi.in2000.team5.data.metWeather.MetWeatherDataSource

data class FrostUiState(
    val data: List<TSeries>? = emptyList(),
    val monthlyAverages: List<MonthlyData>? = null, // New property for monthly averages
    var loading: Boolean = false,
    var location: String = ""
)

class FrostViewModel : ViewModel() {

    val repo: FrostRepo = FrostRepo(FrostDataSource())
    private val _uiState = MutableStateFlow(FrostUiState())
    val uiState: StateFlow<FrostUiState> = _uiState.asStateFlow()

    private val metRepo = metWeatherRepo(MetWeatherDataSource())

    var initialised = false

    @RequiresApi(Build.VERSION_CODES.O)
    fun getWeatherData(loc: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (initialised) {
                return@launch
            }
            _uiState.update { it.copy(loading = true) }
            try {
                initialised = true
                val data = repo.getWeatherByAdress(loc)
                val snowAverage = repo.getMeanSnow(loc)

// TODO: Jobb videre her. Få til å syntes i Screen.
                Log.d("viewmodel", "Fetched data, $data")
                Log.d("viewmodel", "Fetched snow average, $snowAverage" )
                _uiState.update { it.copy(data = data) }
                if (data != null) {
                    _uiState.update { it.copy(loading = false) }
                }
            } catch (e: Exception) {
                Log.e("ViewModel", "API call failed", e)
            }
        }
        initialised = false
        viewModelScope.launch {
            val zenith = metRepo.getSolarZenith("59.933333", "10.716667")
            Log.d("SOLAR", "Solar zenith angle = \$zenith°")
        }
    }
}