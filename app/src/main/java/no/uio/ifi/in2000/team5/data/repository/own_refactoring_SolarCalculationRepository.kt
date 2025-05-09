package no.uio.ifi.in2000.team5.data.repository

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecast
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecastWithSun
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyProduction
import no.uio.ifi.in2000.team5.model.SolarPanel.SolarPanel
import org.json.JSONObject
import java.lang.Math.toRadians
import kotlin.math.cos
import kotlin.math.exp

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
        //Fetches all time objects, groups by date (first 8 characters) and sums production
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

    //Calculates clear sky irradiance based on solar altitude (H_sun).
    //Returns 0 if the sun is below the horizon.
    fun computeIClear(hSun: Double): Double {
        val zenith = 90.0 - hSun
        if (zenith <= 0) return 0.0
        val cosZen = cos(toRadians(zenith)).takeIf { it > 0 } ?: return 0.0
        val m = 1 / cosZen
        //1361 is the solar constant, 0.14 is the atmospheric coefficient
        return 1361.0 * cosZen * exp(-0.14 * m)
    }

    //Calculates effective incoming solar energy considering cloud cover (0–100%).
    fun computeIncomingSolarEnergy(iClear: Double, cloudFraction: Double): Double =
        iClear * (1 - cloudFraction / 100)

    //Calculates production for the next hour based on effective Gi and temperature.
    fun computeNextHourProduction(
        iClear: Double,
        tempNext: Double,
        snowFraction: Double,
        panel: SolarPanel
    ): Double {
        val effective = iClear * (1 - snowFraction)
        return calculateHourlyProduction(effective, tempNext, panel)
    }

    //Common method for hourly production, used by calculateAverageDailyProduction
    // and computeNextHourProduction.
    private fun calculateHourlyProduction(gi: Double, temp: Double, panel: SolarPanel): Double =
        panel.area * gi * panel.efficiency * (1 + panel.gamma * (temp - panel.Tref))


    //Retrieve the solar altitude H_sun for a given time from PVGIS JSON.
    //@param json PVGIS response with "outputs" -> "hourly"
    //@param targetTime ISO string exactly as in the forecast list, e.g. "2025-05-05T21:00:00Z"
    //@return H_sun in degrees, or null if not found

    @SuppressLint("DefaultLocale")
    fun getHSunForTime(json: JSONObject, targetTimeIso: String): Double? {
        val hours = json.getJSONObject("outputs").getJSONArray("hourly")

        //Build the PVGIS-format prefix: "YYYYMMDD:HH"
        // e.g. ISO "2025-05-06T15:00:00Z" → "20200506:15"
        val year  = 2020
        val month = targetTimeIso.substring(5, 7)
        val day   = targetTimeIso.substring(8, 10)
        val hour  = targetTimeIso.substring(11, 13)
        val target = "$year$month$day:$hour"

        for (i in 0 until hours.length()) {
            val entry = hours.getJSONObject(i)
            val time  = entry.getString("time")  // e.g. "20200506:1511"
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
        // 1) Time-for-time-weather
        val weatherList: List<HourlyForecast> =
            LocationForecastRepository.getHourlyForecast(lat, lon)

        // 2) Enrich with H_sun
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
                //skip if H_sun is not found for that specific hour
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

    //Takes a list of HourlyForecastWithSun (time, CF, T, H_sun)
    // and calculates hourly power production with current panel and snow parameters.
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
