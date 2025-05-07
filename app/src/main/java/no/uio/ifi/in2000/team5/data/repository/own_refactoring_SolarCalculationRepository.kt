package no.uio.ifi.in2000.team5.data.repository

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecast
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecastWithSun
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyProduction

import no.uio.ifi.in2000.team5.model.SolarPanel.*
import org.json.JSONObject
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.exp
import java.lang.Math.toRadians
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Repository for solenergiberegninger.
 * Inneholder metoder for å kalkulere daglig produksjon,
 * klar-himmel-irradians og neste time-produksjon.
 */
object own_refactoring_SolarCalculationRepository {

    // private const val TAG = "LocationForecastRepo"
    private const val TAG = "SolarCalcRepo"

    /**
     * Kalkulerer gjennomsnittlig daglig produksjon for et solpanel.
     * Grupperer timelige verdier per dag og tar gjennomsnitt.
     */
    fun calculateAverageDailyProduction(json: JSONObject, panel: SolarPanel): Double {
        val hours = json.getJSONObject("outputs").getJSONArray("hourly")
        // Henter alle timeobjekter, grupperer på dato (første 8 tegn) og summerer produksjon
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

    /**
     * Beregner klar-himmel-irradians basert på solhøyde (H_sun).
     * Returnerer 0 hvis sol står under horisonten.
     */
    fun computeIClear(hSun: Double): Double {
        val zenith = 90.0 - hSun
        if (zenith <= 0) return 0.0
        val cosZen = cos(toRadians(zenith)).takeIf { it > 0 } ?: return 0.0
        val m = 1 / cosZen
        // 1361 er solkonstant, 0.14 er atmosfærisk koeffisient
        return 1361.0 * cosZen * exp(-0.14 * m)
    }

    /**
     * Beregner effektiv innkommende solenergi med hensyn på skydekke (0–100%).
     */
    fun computeIncomingSolarEnergy(iClear: Double, cloudFraction: Double): Double =
        iClear * (1 - cloudFraction / 100)

    /**
     * Kalkulerer produksjon neste time basert på effektive Gi og temperatur.
     */
    fun computeNextHourProduction(
        iClear: Double,
        tempNext: Double,
        snowFraction: Double,
        panel: SolarPanel
    ): Double {
        val effective = iClear * (1 - snowFraction)
        return calculateHourlyProduction(effective, tempNext, panel)
    }

    /**
     * Felles metode for timeproduksjon, brukt av calculateAverageDailyProduction
     * og computeNextHourProduction.
     */
    private fun calculateHourlyProduction(gi: Double, temp: Double, panel: SolarPanel): Double =
        panel.area * gi * panel.efficiency * (1 + panel.gamma * (temp - panel.Tref))


    /**
     * Henter solhøyde H_sun for et gitt tidspunkt fra PVGIS-JSON.
     * @param json PVGIS-svar med "outputs" → "hourly"
     * @param targetTime ISO-streng nøyaktig slik som i forecast-lista, f.eks. "2025-05-05T21:00:00Z"
     * @return H_sun i grader, eller null hvis ikke funnet
     */

    @SuppressLint("DefaultLocale")
    fun getHSunForTime(json: JSONObject, targetTimeIso: String): Double? {
        val hours = json.getJSONObject("outputs").getJSONArray("hourly")

        // Bygg opp PVGIS-format prefix: "YYYYMMDD:HH"
        // f.eks. ISO "2025-05-06T15:00:00Z" → "20200506:15"
        val year  = 2020
        val month = targetTimeIso.substring(5, 7)
        val day   = targetTimeIso.substring(8, 10)
        val hour  = targetTimeIso.substring(11, 13)
        val target = "$year$month$day:$hour"

        for (i in 0 until hours.length()) {
            val entry = hours.getJSONObject(i)
            val time  = entry.getString("time")  // f.eks. "20200506:1511"
            if (time.startsWith(target)) {
                val hSun = entry.optDouble("H_sun", Double.NaN)
                return if (!hSun.isNaN()) {
                    Log.d(TAG, "H_sun for $targetTimeIso ($time) = $hSun")
                    hSun
                } else {
                    Log.d(TAG, "Fant entry for $time men H_sun var NaN")
                    null
                }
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
        // 1) Time-for-time-vær
        val weatherList: List<HourlyForecast> =
            LocationForecastRepository.getHourlyForecast(lat, lon)

        // 2) Berik med H_sun
        val enriched = weatherList.mapNotNull { entry ->
            val hSun = getHSunForTime(jsonObj, entry.time)
            if (hSun != null) {
                HourlyForecastWithSun(
                    time = entry.time,
                    cloudFraction = entry.cloudFraction,
                    airTemperature = entry.airTemperature,
                    hSun = hSun
                )
            } else {
                // hopper over om vi ikke finner H_sun for akkurat denne timen
                null
            }
        }

        // 3) Logging
        Log.d(TAG, "Beriket ${enriched.size} timer med solhøyde")
        enriched.forEach { e ->
            Log.d(TAG, "[${e.time}] CF=${e.cloudFraction}, T=${e.airTemperature}, H_sun=${e.hSun}")
        }

        return enriched
    }

    /**
     * Tar en liste med HourlyForecastWithSun (time, CF, T, H_sun)
     * og beregner strømproduksjon per time med gjeldende panel- og snøparametre.
     */

    fun calculateHourlyProductionList(
        forecast: List<HourlyForecastWithSun>,
        panel: SolarPanel,
        snowFraction: Double
    ): List<HourlyProduction> {
        return forecast.map { entry ->
            val zenith = 90.0 - entry.hSun
            val iClear = computeIClear(entry.hSun)
            val gi     = computeIncomingSolarEnergy(iClear, entry.cloudFraction)
            val power  = computeNextHourProduction(gi, entry.airTemperature, snowFraction, panel)
            HourlyProduction(
                time = entry.time,
                cloudFraction   = entry.cloudFraction,
                airTemperature  = entry.airTemperature,
                hSun            = entry.hSun,
                productionW     = power
            )
        }
    }
}
