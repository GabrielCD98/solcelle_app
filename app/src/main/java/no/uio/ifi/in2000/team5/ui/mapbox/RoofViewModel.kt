package no.uio.ifi.in2000.team5.ui.mapbox

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel

class RoofViewModel : ViewModel() {
    private val _roofMap = mutableStateMapOf<Int, Roof>()
    val roofMap: Map<Int, Roof> get() = _roofMap

    fun addRoof(roof: Roof) {
        _roofMap[roof.fid] = roof
    }
}