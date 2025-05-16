package no.uio.ifi.in2000.team5.data.repository

import android.content.Context
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import no.uio.ifi.in2000.team5.model.profile.Profile

// Simple storage of user profiles in SharedPreferences as JSON.
// Allows multiple profiles with unique names.
object ProfilesRepository {
    private const val PREFS_NAME = "profiles_prefs"
    private const val KEY_PROFILES = "profiles"
    private val gson = Gson()

    private fun getPrefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // Retrieves all stored profiles.
    fun loadProfiles(context: Context): MutableList<Profile> {
        val json = getPrefs(context).getString(KEY_PROFILES, null)
        return if (json.isNullOrEmpty()) {
            mutableListOf()
        } else {
            val type = object : TypeToken<MutableList<Profile>>() {}.type
            gson.fromJson(json, type)
        }
    }

    // Stores a profile if the name does not already exist.
    // Returns true if successful, false if duplicate name.
    fun saveProfile(context: Context, profile: Profile): Boolean {
        val profiles = loadProfiles(context)
        if (profiles.any { it.name == profile.name }) return false
        profiles.add(profile)
        getPrefs(context).edit { putString(KEY_PROFILES, gson.toJson(profiles)) }
        return true
    }

    // Deletes a profile with the given name.
    // @return true if a profile was actually removed.
    fun deleteProfile(context: Context, name: String): Boolean {
        val profiles = loadProfiles(context)
        val removed = profiles.removeAll { it.name == name }
        if (removed) {
            getPrefs(context).edit { putString(KEY_PROFILES, gson.toJson(profiles)) }
        }
        return removed
    }
}
