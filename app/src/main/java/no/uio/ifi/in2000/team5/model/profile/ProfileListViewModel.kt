// File: ProfileListViewModel.kt
package no.uio.ifi.in2000.team5.ui.profile

import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import no.uio.ifi.in2000.team5.model.profile.Profile
import no.uio.ifi.in2000.team5.ui.mapbox.RoofViewModel

/**
 * ViewModel holding a list of saved profiles.
 */
class ProfileListViewModel : ViewModel() {
    // Observable list of profiles
    private val _profiles = mutableStateListOf<Profile>()
    val profiles: List<Profile> get() = _profiles

    /**
     * Adds a new profile to the list
     */
    fun addProfile(profile: Profile) {
        _profiles.add(profile)
    }

    /**
     * Removes a profile from the list
     */
    fun removeProfile(profile: Profile) {
        _profiles.remove(profile)
    }
}


