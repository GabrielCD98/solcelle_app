package no.uio.ifi.in2000.team5.ui
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team5.data.frost.FrostRepo
import no.uio.ifi.in2000.team5.model.FrostResponse
import no.uio.ifi.in2000.team5.model.TSeries
data class FrostUiState(
    val data:List<TSeries>? = emptyList()
)
class FrostViewModel: ViewModel(){
    private var _uiState = MutableStateFlow(FrostUiState())
    //val uiState: StateFlow<FrostUiState> =_uiState.asStateFlow()
    val repo = FrostRepo()
    private val _weatherList = MutableStateFlow<FrostResponse?>(null)
    val weatherList: StateFlow<FrostResponse?> = _weatherList.asStateFlow()

    init {
        getWeatherData()
    }
    private fun getWeatherData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val data = repo.getSampleData()
                if (data != null) {
                    _weatherList.emit(data)
                } else{
                    Log.d("ViewModel","Cant get data")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}