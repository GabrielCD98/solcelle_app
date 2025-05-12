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
     * Returnerer solens azimut (grader fra nord, med klokken)
     * for gitt ISO-tidsstempel og posisjon (lat, lon).
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun getAzimuth(timeIso: String, lat: Double, lon: Double): Double {
        // Parse ISO-tidspunkt
        val dateTime = ZonedDateTime.parse(timeIso)

        // Beregn DeltaT for nøyaktighet
        val deltaT = DeltaT.estimate(dateTime.toLocalDate())

        // Standard atmosfærisk korreksjon
        val pressure = 1013.25  // hPa
        val tempC    = 15.0     // °C
        val elevationM = 0.0    // bruk 0m hvis du ikke har høyde

        // SPA-kalkulasjon
        val position = SPA.calculateSolarPosition(
            dateTime,
            lat,
            lon,
            elevationM,
            deltaT,
            pressure,
            tempC
        )

        val azimuthDeg = position.azimuth
        Log.d(TAG, "Azimuth for $timeIso @($lat,$lon) = %.2f°".format(azimuthDeg))
        return azimuthDeg
    }
}
