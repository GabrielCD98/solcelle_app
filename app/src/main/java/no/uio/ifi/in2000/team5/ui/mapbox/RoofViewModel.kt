// File: RoofViewModel.kt
package no.uio.ifi.in2000.team5.ui.mapbox

import android.util.Log
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel

// ViewModel managing toggled selection of roofs
class RoofViewModel : ViewModel() {
    private val _roofMap = mutableStateMapOf<Int, Roof>()
    val roofMap: Map<Int, Roof> get() = _roofMap

    fun toggleRoof(roof: Roof) {
        if (_roofMap.containsKey(roof.fid)) {
            _roofMap.remove(roof.fid)
        } else {
            _roofMap[roof.fid] = roof
        }
    }

    /** Oppdaterer panelCount for et tak og logger resultatet. */
    fun updatePanelCount(fid: Int, count: Int, index: Int) {
        _roofMap[fid]?.let { oldRoof ->
            _roofMap[fid] = oldRoof.copy(panelCount = count)
            Log.d("RoofSelection", "Takflate ${index + 1}: ${count} kvm")
        }
    }
}
