// SolarPositionLogger.kt
package no.uio.ifi.in2000.team5.model.sun

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import net.e175.klaus.solarpositioning.SPA
import net.e175.klaus.solarpositioning.DeltaT
import java.time.ZonedDateTime

/**
 * Utility object for logging the solar azimuth (and a placeholder zenith) for Oslo.
 * Can be invoked from anywhere in the app to output the current solar direction.
 */
object SolarPositionLogger {
    private const val TAG = "SolarPosition"

    /**
     * Calculates and logs the current solar azimuth for Oslo.
     * Uses fixed coordinates for Oslo city center.
     * Zenith is currently logged as a constant placeholder value.
     *
     * Requires API level 26 (Android O) or higher due to ZonedDateTime usage.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun logCurrentSunAzimuth() {
        // Geographic coordinates for Oslo, Norway
        val latitude  = 59.9111    // Latitude in decimal degrees
        val longitude = 10.7579    // Longitude in decimal degrees
        val elevationM = 190.0     // Elevation above sea level in meters

        // Get the current date and time in UTC
        val dateTime = ZonedDateTime.now()

        // Estimate DeltaT (difference between Terrestrial Time and UT1)
        val deltaT = DeltaT.estimate(dateTime.toLocalDate())

        // Standard atmospheric conditions for refraction correction
        val pressure = 1010.0  // Mean sea-level pressure in hPa
        val tempC    = 10.0    // Mean temperature in degrees Celsius

        // Calculate full solar position to retrieve the azimuth
        // The other values are required for the SPA calculation but are not used
        // in further calculations
        val position = SPA.calculateSolarPosition(
            dateTime,
            latitude,
            longitude,
            elevationM,
            deltaT,
            pressure,
            tempC
        )

        // Extract the azimuth angle from north (clockwise)
        val azimuthDeg = position.azimuth

        // Log the results to Logcat at DEBUG level
        Log.d(TAG, "Azimuth: %.2f°".format(
            azimuthDeg,
        ))
    }
}
