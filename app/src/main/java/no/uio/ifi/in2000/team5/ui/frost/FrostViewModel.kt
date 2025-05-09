package no.uio.ifi.in2000.team5.ui.frost

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource

data class FrostUiState(
    val data: List<TSeries>? = emptyList(),
    val meanTemps: List<MonthlyData>? = emptyList(),
    val meanCloud: List<MonthlyData>? = emptyList(),
    val meanSnow: List<MonthlyData>? = emptyList(),

    var loading: Boolean = false,
    var location: String = ""
)

class FrostViewModel(
    private val repo: FrostRepo = FrostRepo(
        dataSource = FrostDataSource(),
        geoSource = GeoLocDataSource()
    ),
    private val weatherRepo: WeatherRepo = WeatherRepo(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(FrostUiState())
    val uiState: StateFlow<FrostUiState> = _uiState.asStateFlow()

    var initialised = false

    @RequiresApi(Build.VERSION_CODES.O)
    fun getWeatherData() {
        viewModelScope.launch(ioDispatcher) {
            if (initialised) return@launch
            initialised = true
            _uiState.update { it.copy(loading = true) }
            try {
                //fetching data from the repository
                coroutineScope {
                    //starting coroutine for each data source
                    val dataDeferred  = async { repo.getWeatherByAdress(uiState.value.location) }
                    val tempDeferred  = async { repo.getMeanTemp(uiState.value.location) }
                    val cloudDeferred = async { repo.getMeanCloud(uiState.value.location) }
                    val snowDeferred  = async { repo.getMeanSnow(uiState.value.location) }

                    //await for all the data to be fetched
                    val data  = dataDeferred.await()
                    val temp  = tempDeferred.await()
                    val cloud = cloudDeferred.await()
                    val snow  = snowDeferred.await()

                    //updating the UI state with the fetched data
                    _uiState.update { it.copy(data       = data)  }
                    _uiState.update { it.copy(meanTemps  = temp ?.let { weatherRepo.getMonthlyData(it) }) }
                    _uiState.update { it.copy(meanCloud  = cloud?.let { weatherRepo.getMonthlyData(it) }) }
                    _uiState.update { it.copy(meanSnow   = snow ?.let { weatherRepo.getMonthlyData(it) }) }
                    _uiState.update { it.copy(loading    = false) }
                }
            } catch (e: Exception) {
                Log.e("ViewModel", "API call failed", e)
            } finally {
                initialised = false
            }
        }
    }
    fun setLoc(loc:String){
        _uiState.update {it.copy(location=loc)}
    }
}




