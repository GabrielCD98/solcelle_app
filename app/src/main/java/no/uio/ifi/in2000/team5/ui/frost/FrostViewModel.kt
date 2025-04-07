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
import no.uio.ifi.in2000.team5.data.avarages.WeatherRepo
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource
import no.uio.ifi.in2000.team5.data.frost.FrostRepo
import no.uio.ifi.in2000.team5.data.metWeather.metWeatherRepo
import no.uio.ifi.in2000.team5.model.FrostLocation.TSeries
import no.uio.ifi.in2000.team5.data.metWeather.MetWeatherDataSource
import no.uio.ifi.in2000.team5.model.location.AddressLocation

data class FrostUiState(
    val data: List<TSeries>? = emptyList(),
    val meanTemps: List<MonthlyData>? = emptyList(),
    val meanCloud: List<MonthlyData>? = emptyList(),
    val meanSnow: List<MonthlyData>? = emptyList(),

    var loading: Boolean = false,
    var location: String = ""
)

class FrostViewModel : ViewModel() {

    val repo: FrostRepo = FrostRepo(FrostDataSource())
    private val _uiState = MutableStateFlow(FrostUiState())
    val uiState: StateFlow<FrostUiState> = _uiState.asStateFlow()

    val weatherRepo = WeatherRepo()
    var initialised = false

    @RequiresApi(Build.VERSION_CODES.O)
    fun getWeatherData(loc: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (initialised) {
                return@launch
            }
            initialised = true

            _uiState.update { it.copy(loading = true) }
            try {
                val location: AddressLocation? = repo.getGeoLoc(loc)
                if (location != null) {
                    _uiState.update {it.copy(location = location.display_name)}
                }
                val data = location?.let { repo.getWeatherByAdress(it.lat,location.lon) }
                val temp = repo.getMeanTemp(loc)
                val cloud = repo.getMeanCloud(loc)
                val snow = repo.getMeanSnow(loc)
                Log.d("Viewmodel","Getting mean temp ${temp}")

                _uiState.update { it.copy(data = data) }
                _uiState.update { it.copy(meanTemps = temp?.let { it1 ->
                    weatherRepo.getMonthlyData(
                        it1
                    )
                }) }
                _uiState.update { it.copy(meanSnow = snow?.let { it1 ->
                    weatherRepo.getMonthlyData(
                        it1
                    )
                }) }
                _uiState.update { it.copy(meanCloud = cloud?.let { it1 ->
                    weatherRepo.getMonthlyData(
                        it1
                    )
                }) }

                if (data != null) {
                    _uiState.update { it.copy(loading = false) }
                }
            } catch (e: Exception) {
                Log.e("ViewModel", "API call failed", e)
            }
        }
        initialised = false

    }
}