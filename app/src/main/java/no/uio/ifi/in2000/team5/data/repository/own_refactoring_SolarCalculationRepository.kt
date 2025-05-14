package no.uio.ifi.in2000.team5.data.repository

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import no.uio.ifi.in2000.team5.data.avarages.MonthlyData
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecast
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecastWithSun
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyProduction
import no.uio.ifi.in2000.team5.model.solarPanel.SolarPanel
import no.uio.ifi.in2000.team5.model.sun.SolarPositionLogger
import no.uio.ifi.in2000.team5.model.roof.Roof
import org.json.JSONObject
import java.lang.Math.toRadians
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin

//Repository for solar energy calculations.
//Contains methods for calculating daily production,
// clear-sky irradiance and next hour production.
// Repository for solar energy calculations.
// Contains methods for calculating daily production, clear-sky irradiance, and hourly output per roof.
object own_refactoring_SolarCalculationRepository {

    private const val TAG = "SolarCalcRepo"

    // Calculates the average daily energy output for a single panel:
    // Groups hourly PVGIS values by date and averages the daily sums.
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

    // Computes clear-sky irradiance based on the sun's altitude (H_sun).
    // Uses the Kasten and Young air mass approximation and an exponential decay.
    fun computeIClear(hSun: Double): Double {
        val zenith = 90.0 - hSun
        if (zenith <= 0) return 0.0
        val cosZen = cos(toRadians(zenith)).takeIf { it > 0 } ?: return 0.0
        val m = 1 / cosZen
        return 1361.0 * cosZen * exp(-0.14 * m)
    }

    // Applies cloud cover fraction to the clear-sky irradiance.
    fun computeIncomingSolarEnergy(iClear: Double, cloudFraction: Double): Double =
        iClear * (1 - cloudFraction / 100)

    // Legacy method for next-hour output; superseded by angle-corrected logic below.
    fun computeNextHourProduction(
        iClear: Double,
        tempNext: Double,
        snowFraction: Double,
        panel: SolarPanel
    ): Double {
        val effective = iClear * (1 - snowFraction)
        return calculateHourlyProduction(effective, tempNext, panel)
    }

    // Core formula for hourly electrical output of a panel:
    // area × irradiance × efficiency × temperature correction factor
    fun calculateHourlyProduction(gi: Double, temp: Double, panel: SolarPanel): Double =
        panel.area * gi * panel.efficiency * (1 + panel.gamma * (temp - panel.Tref))

    // Extracts the sun altitude (H_sun) for a given ISO timestamp from PVGIS JSON.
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
        Log.d(TAG, "No H_sun entry found for $targetTimeIso (searched prefix $target)")
        return null
    }

    // Fetches hourly weather data and enriches with PVGIS sun altitude (H_sun).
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
        Log.d(TAG, "Enriched ${enriched.size} hours with sun altitude")
        enriched.forEach { e ->
            Log.d(TAG, "[${e.time}] CF=${e.cloudFraction}, T=${e.airTemperature}, H_sun=${e.hSun}")
        }
        return enriched
    }

    /**
     * Calculates hourly production for each roof.
     * Steps:
     * 1) Compute clear-sky and cloud-corrected irradiance.
     * 2) Retrieve sun azimuth via SolarPositionLogger for given time and location.
     * 3) Build sun direction vector from altitude and azimuth.
     * 4) Retrieve roof normal vector (normalX, normalY, normalZ).
     * 5) Compute angle factor = max(0, dot(normal, sunVector)).
     * 6) Apply snow correction to irradiance.
     * 7) Scale panel area by panelCount.
     * 8) Use calculateHourlyProduction to get power output.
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
            // 1) Compute clear-sky and cloud-corrected irradiance
            val iClear = computeIClear(entry.hSun)
            val gi = computeIncomingSolarEnergy(iClear, entry.cloudFraction)

            // 2) Retrieve sun azimuth (degrees from North)
            val sunAzimuthDeg = SolarPositionLogger.getAzimuth(entry.time, lat, lon)
            Log.d(TAG, "Azimuth for ${entry.time} = $sunAzimuthDeg°")

            // 3) Construct sun direction vector
            val altRad = toRadians(entry.hSun)
            val aziRad = toRadians(sunAzimuthDeg)
            val sunX = cos(altRad) * sin(aziRad)
            val sunY = cos(altRad) * cos(aziRad)
            val sunZ = sin(altRad)

            // 4) Roof normal vector components
            val nx = roof.normalX
            val ny = roof.normalY
            val nz = roof.normalZ

            // 5) Angle correction factor = dot(normal, sunVector)
            val dot = nx * sunX + ny * sunY + nz * sunZ
            val angleFactor = max(0.0, dot)

            // 6) Effective irradiance on the panel surface
            val giEff = gi * angleFactor
            val effective = giEff * (1 - snowFraction)

            // 7) Total panel area = number of panels × area per panel
            val totalArea = roof.panelCount * panel.area
            val adjPanel = panel.copy(area = totalArea)

            // 8) Compute  hourly output using core formula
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


    fun calculateAnnualProduction(
        sunData: List<Triple<String, Double, Double>>,
        monthlyTemp: List<MonthlyData>,
        monthlyCloud: List<MonthlyData>,
        monthlySnow: List<MonthlyData>,
        roof: Roof,
        panel: SolarPanel
    ): Pair<Double, Double> {
        var totalWh = 0.0
        sunData.forEach { (timeIso, hSun, azimuthDeg) ->
            // month key "MM"
            val monthKey = timeIso.substring(5,7)
            val Tavg     = monthlyTemp.first  { it.month == monthKey }.sum
            val Cavg     = monthlyCloud.first { it.month == monthKey }.sum
            val rawSnow  = monthlySnow.first { it.month == monthKey }.sum

            // konverter snø fra mm til [0..1]
            val snowFrac = (rawSnow / 100.0).coerceIn(0.0, 1.0)

            // clear-sky og skykorreksjon
            val iClear = computeIClear(hSun)
            val gi     = computeIncomingSolarEnergy(iClear, Cavg)

            // sol-vektor
            val altRad = toRadians(hSun)
            val aziRad = toRadians(azimuthDeg)
            val sunX   = cos(altRad) * sin(aziRad)
            val sunY   = cos(altRad) * cos(aziRad)
            val sunZ   = sin(altRad)

            // taknormal-vektor
            val dot = roof.normalX * sunX + roof.normalY * sunY + roof.normalZ * sunZ
            val angleFactor = max(0.0, dot)

            // effektiv irradians på panelet, med snøkorreksjon
            val giEff = gi * angleFactor * (1 - snowFrac)

            // juster total panel-areal
            val totalArea = roof.panelCount * panel.area
            val adjPanel  = panel.copy(area = totalArea)

            // produksjon denne timen
            val p = calculateHourlyProduction(giEff, Tavg, adjPanel)
            totalWh += p
        }
        val avgDaily = totalWh / 365.0
        return Pair(totalWh, avgDaily)
    }
}

