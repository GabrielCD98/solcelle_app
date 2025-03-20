package no.uio.ifi.in2000.team5.ui.frost
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource
import no.uio.ifi.in2000.team5.data.frost.FrostRepo
import no.uio.ifi.in2000.team5.model.TSeries

data class FrostUiState(
    val data:List<TSeries>? = emptyList(),
    var loading: Boolean = false,
    var location:String =""
)
class FrostViewModel: ViewModel(){

    val repo:FrostRepo=FrostRepo(FrostDataSource())
    private val _uiState = MutableStateFlow(FrostUiState())
    val uiState: StateFlow<FrostUiState> = _uiState.asStateFlow()
/*
    init {
        getWeatherData()
    }*/
    var initialised = false
    fun getWeatherData(loc:String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(loading=true) }

            try {
                val data = repo.getExampleData(loc)
                initialised = true
                Log.d("viewmodel","Fetched data, $data")
                _uiState.update { it.copy(data = data) }

                if(data!=null){
                    _uiState.update {it.copy(loading=false)}
                }

            } catch (e: Exception) {
                Log.e("ViewModel", "API call failed", e)

            }
        }
    }
}