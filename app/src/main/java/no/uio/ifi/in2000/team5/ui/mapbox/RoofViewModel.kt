// File: RoofViewModel.kt
package no.uio.ifi.in2000.team5.ui.mapbox

import android.util.Log
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import no.uio.ifi.in2000.team5.model.profile.Profile
import no.uio.ifi.in2000.team5.model.roof.Roof
import no.uio.ifi.in2000.team5.model.solarPanel.SolarPanel
import no.uio.ifi.in2000.team5.model.solarPanel.SolarPanelTypes


class RoofViewModel : ViewModel() {
    private val _roofMap = mutableStateMapOf<Int, Roof>()




    // Used to set the correct vaules on MainScreen if editing og viewing a saved profile
    val roofMap: Map<Int, Roof> get() = _roofMap
    var currentPanelType: SolarPanel? = null
    var currentProfileName: String? = null
        private set

    // Toggles the selection of a roof when mapbox registers a click
    fun toggleRoof(roof: Roof) {
        if (_roofMap.containsKey(roof.fid)) {
            _roofMap.remove(roof.fid)
        } else {
            _roofMap[roof.fid] = roof
        }
    }

    /**
     * Oppdaterer antall valgte paneler for en takflate.
     */
    fun updatePanelCount(fid: Int, count: Int) {
        _roofMap[fid]?.let { oldRoof ->
            _roofMap[fid] = oldRoof.copy(panelCount = count)
            Log.d("RoofSelection", "Takflate ID $fid: oppdatert til $count paneler")
        }
    }


    fun loadProfile(profile: Profile) {
        currentPanelType = profile.panelType
        currentProfileName = profile.name
        _roofMap.clear()
        profile.roofs.forEach { roof ->
            _roofMap[roof.fid] = roof  // Merk at roof.panelCount allerede er satt
        }
    }
}
