package no.uio.ifi.in2000.team5.data.repository

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecast
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecastWithSun
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyProduction
import no.uio.ifi.in2000.team5.model.SolarPanel.SolarPanel
import no.uio.ifi.in2000.team5.model.sun.SolarPositionLogger
import no.uio.ifi.in2000.team5.ui.mapbox.Roof
import org.json.JSONObject
import java.lang.Math.toRadians
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin

//Repository for solar energy calculations.
//Contains methods for calculating daily production,
// clear-sky irradiance and next hour production.
object own_refactoring_SolarCalculationRepository {

    // private const val TAG = "LocationForecastRepo"
    private const val TAG = "SolarCalcRepo"

     //Calculates the average daily production for a solar panel.
    //Groups hourly values by day and averages them.
     fun calculateAverageDailyProduction(json: JSONObject, panel: SolarPanel): Double {
         val hours = json.getJSONObject("outputs").getJSONArray("hourly")
         return (0 until hours.length())
             .map { hours.getJSONObject(it) }
             .groupBy { it.getString("time").substring(0, 8) }
             .mapValues { (_, entries) ->
                 entries.sumOf { hourlyEntry ->
                     calculateHourlyProduction(
                         hourlyEntry.optDouble("G(i)", 0.0),
                         hourlyEntry.optDouble("T2m", panel.Tref),
                         panel
                     )
                 }
             }
             .values
             .average()
     }

    fun computeIClear(hSun: Double): Double {
        val zenith = 90.0 - hSun
        if (zenith <= 0) return 0.0
        val cosZen = cos(toRadians(zenith)).takeIf { it > 0 } ?: return 0.0
        val m = 1 / cosZen
        return 1361.0 * cosZen * exp(-0.14 * m)
    }

    fun computeIncomingSolarEnergy(iClear: Double, cloudFraction: Double): Double =
        iClear * (1 - cloudFraction / 100)

    fun computeNextHourProduction(
        iClear: Double,
        tempNext: Double,
        snowFraction: Double,
        panel: SolarPanel
    ): Double {
        val effective = iClear * (1 - snowFraction)
        return calculateHourlyProduction(effective, tempNext, panel)
    }

    fun calculateHourlyProduction(gi: Double, temp: Double, panel: SolarPanel): Double =
        panel.area * gi * panel.efficiency * (1 + panel.gamma * (temp - panel.Tref))

    @SuppressLint("DefaultLocale")
    fun getHSunForTime(json: JSONObject, targetTimeIso: String): Double? {
        val hours = json.getJSONObject("outputs").getJSONArray("hourly")
        val year  = 2020
        val month = targetTimeIso.substring(5, 7)
        val day   = targetTimeIso.substring(8, 10)
        val hour  = targetTimeIso.substring(11, 13)
        val target = "$year$month$day:$hour"
        for (i in 0 until hours.length()) {
            val entry = hours.getJSONObject(i)
            val time  = entry.getString("time")
            if (time.startsWith(target)) {
                val hSun = entry.optDouble("H_sun", Double.NaN)
                return if (!hSun.isNaN()) {
                    Log.d(TAG, "H_sun for $targetTimeIso ($time) = $hSun")
                    hSun
                } else null
            }
        }
        Log.d(TAG, "Ingen H_sun funnet for $targetTimeIso (søkte på prefix $target)")
        return null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun fetchHourlyForecastWithSun(
        lat: Double,
        lon: Double,
        jsonObj: JSONObject
    ): List<HourlyForecastWithSun> {
        val weatherList: List<HourlyForecast> =
            LocationForecastRepository.getHourlyForecast(lat, lon)
        val enriched = weatherList.mapNotNull { entry ->
            val hSun = getHSunForTime(jsonObj, entry.time)
            hSun?.let { HourlyForecastWithSun(entry.time, entry.cloudFraction, entry.airTemperature, it) }
        }
        Log.d(TAG, "Beriket ${enriched.size} timer med solhøyde")
        enriched.forEach { e ->
            Log.d(TAG, "[${e.time}] CF=${e.cloudFraction}, T=${e.airTemperature}, H_sun=${e.hSun}")
        }
        return enriched
    }

    /**
     * Oppdatert: Beregn timeproduksjon per tak med vinkelkorreksjon
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun calculateHourlyProductionList(
        forecast: List<HourlyForecastWithSun>,
        roof: Roof,
        panel: SolarPanel,
        snowFraction: Double,
        lat: Double,
        lon: Double
    ): List<HourlyProduction> {
        return forecast.mapNotNull { entry ->
            val iClear = computeIClear(entry.hSun)
            val gi = computeIncomingSolarEnergy(iClear, entry.cloudFraction)

            // Hent solazimut fra SPA
            val sunAzimuthDeg = SolarPositionLogger.getAzimuth(entry.time, lat, lon)
            Log.d(TAG, "Azimuth for ${entry.time} = $sunAzimuthDeg°")

            // Bygg enhetsvektor for solretning
            val altRad = toRadians(entry.hSun)
            val aziRad = toRadians(sunAzimuthDeg)
            val sunX = cos(altRad) * sin(aziRad)
            val sunY = cos(altRad) * cos(aziRad)
            val sunZ = sin(altRad)

            // Panelnormal fra Roof
            val nx = roof.normalX
            val ny = roof.normalY
            val nz = roof.normalZ

            // Vinkelkorreksjonsfaktor (dot-produkt)
            val dot = nx * sunX + ny * sunY + nz * sunZ
            val angleFactor = max(0.0, dot)

            // Effektiv irradians på panelet
            val giEff = gi * angleFactor
            val effective = giEff * (1 - snowFraction)

            // Areal = antall paneler * areal per panel
            val totalArea = roof.panelCount * panel.area
            val adjPanel = panel.copy(area = totalArea)

            val power = calculateHourlyProduction(effective, entry.airTemperature, adjPanel)
            HourlyProduction(
                time = entry.time,
                cloudFraction = entry.cloudFraction,
                airTemperature = entry.airTemperature,
                hSun = entry.hSun,
                productionW = power
            )
        }
    }
}

