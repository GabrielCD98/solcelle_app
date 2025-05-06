// File: RoofViewModel.kt
package no.uio.ifi.in2000.team5.ui.mapbox

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel

// ViewModel managing toggled selection of roofs
class RoofViewModel : ViewModel() {
    private val _roofMap = mutableStateMapOf<Int, Roof>()
    val roofMap: Map<Int, Roof> get() = _roofMap

    // Toggles a roof: adds if absent, removes if present
    fun toggleRoof(roof: Roof) {
        if (_roofMap.containsKey(roof.fid)) {
            _roofMap.remove(roof.fid)
        } else {
            _roofMap[roof.fid] = roof
        }
    }
}
