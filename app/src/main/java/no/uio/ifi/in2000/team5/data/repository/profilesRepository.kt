package no.uio.ifi.in2000.team5.data.repository


import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import no.uio.ifi.in2000.team5.model.profile.Profile


/**
 * Enkel lagring av brukerprofiler i SharedPreferences som JSON.
 * Tillater flere profiler med unike navn.
 */


/**
 * Enkel lagring av brukerprofiler i SharedPreferences som JSON.
 * Tillater flere profiler med unike navn.
 */
object ProfilesRepository {
    private const val PREFS_NAME = "profiles_prefs"
    private const val KEY_PROFILES = "profiles"
    private val gson = Gson()

    private fun getPrefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Henter alle lagrede profiler.
     */
    fun loadProfiles(context: Context): MutableList<Profile> {
        val json = getPrefs(context).getString(KEY_PROFILES, null)
        return if (json.isNullOrEmpty()) {
            mutableListOf()
        } else {
            val type = object : TypeToken<MutableList<Profile>>() {}.type
            gson.fromJson(json, type)
        }
    }

    /**
     * Lagrer en profil hvis navnet ikke finnes fra før.
     * @return true hvis vellykket, false om duplikatnavn.
     */
    fun saveProfile(context: Context, profile: Profile): Boolean {
        val profiles = loadProfiles(context)
        if (profiles.any { it.name == profile.name }) return false
        profiles.add(profile)
        getPrefs(context).edit().putString(KEY_PROFILES, gson.toJson(profiles)).apply()
        return true
    }

    /**
     * Sletter en profil med gitt navn.
     * @return true hvis en profil faktisk ble fjernet.
     */
    fun deleteProfile(context: Context, name: String): Boolean {
        val profiles = loadProfiles(context)
        val removed = profiles.removeAll { it.name == name }
        if (removed) {
            getPrefs(context).edit().putString(KEY_PROFILES, gson.toJson(profiles)).apply()
        }
        return removed
    }
}
