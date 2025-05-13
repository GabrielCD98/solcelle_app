package no.uio.ifi.in2000.team5.utility.calculations.solarenergy

import android.app.Application
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import no.uio.ifi.in2000.team5.data.Remote.PvgisApi
import no.uio.ifi.in2000.team5.data.repository.ProfilesRepository
import no.uio.ifi.in2000.team5.data.repository.own_refactoring_SolarCalculationRepository
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecastWithSun
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyProduction
import no.uio.ifi.in2000.team5.model.SolarPanel.SolarPanel
import no.uio.ifi.in2000.team5.ui.mapbox.Roof
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.runtime.mutableStateOf
import no.uio.ifi.in2000.team5.data.repository.PanelsRepository
import no.uio.ifi.in2000.team5.model.sun.SolarPositionLogger
import org.json.JSONObject


/**
 * Holds hourly production and total energy output for a single roof.
 */
data class RoofProduction(
    val roofId: Int,
    val hourly: List<HourlyProduction>,
    val totalWh: Double
)

/**
 * Summary of total production per roof.
 */
data class RoofSummary(
    val roofId: Int,
    val totalWh: Double
)

class CalculationViewModel(
    application: Application
) : AndroidViewModel(application) {

    // Parser for UTC timestamps
    private val sdfUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    // State variables for error messages and computed values
    var errorMessage                = mutableStateOf<String?>(null)
    var averageDailyProduction     = mutableStateOf<Double?>(null)
    var hSunValue                   = mutableStateOf<Double?>(null)
    var iClearValue                 = mutableStateOf<Double?>(null)
    var nextHourProductionNY       = mutableStateOf<Double?>(null)
    var productionRestOfDay        = mutableStateOf<Double?>(null)
    var productionTomorrow         = mutableStateOf<Double?>(null)
    var productionDayAfterTomorrow = mutableStateOf<Double?>(null)
    var hourlyProductionList       = mutableStateOf<List<HourlyProduction>>(emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val lat = 59.91  // Oslo
                val lon = 10.75

                // Hent PVGIS-data for år 2020
                val json = PvgisApi.fetchSolarData(
                    lat = lat,
                    lon = lon,
                    startYear = 2020,
                    endYear = 2020
                )

                // Gå gjennom hver timeoppføring og hent tid, H_sun og azimuth
                val hourlyArray = json.getJSONObject("outputs").getJSONArray("hourly")
                val sunData = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    (0 until hourlyArray.length()).mapNotNull { i ->
                        val entry = hourlyArray.getJSONObject(i)
                        val rawTime = entry.getString("time")  // Format: YYYYMMDD:HH
                        // Konverter til ISO-8601: YYYY-MM-DDTHH:00:00Z
                        val year = rawTime.substring(0, 4)
                        val month = rawTime.substring(4, 6)
                        val day = rawTime.substring(6, 8)
                        val hour = rawTime.substring(9, 11)
                        val isoTime = "${year}-${month}-${day}T${hour}:00:00Z"

                        // Hent H_sun
                        val hSun = entry.optDouble("H_sun", Double.NaN).takeIf { !it.isNaN() }
                            ?: return@mapNotNull null

                        // Hent azimuth
                        val azimuth = SolarPositionLogger.getAzimuth(isoTime, lat, lon)

                        Triple(isoTime, hSun, azimuth)
                    }
                } else {
                    Log.w("CalculationVM", "Pre-O enheter kan ikke parse tid; hopper over sunData.")
                    emptyList()
                }

                // Oppdater UI-tråd med antall og eventuelt logg første og siste oppføring
                withContext(Dispatchers.Main) {
                    Log.d("CalculationVM", "Sun data entries: ${sunData.size}")
                    if (sunData.isNotEmpty()) {
                        val first = sunData.first()
                        val last = sunData.last()
                        Log.d("CalculationVM", "Første: time=${first.first}, H_sun=${first.second}, azimuth=${first.third}")
                        Log.d("CalculationVM", "Siste: time=${last.first}, H_sun=${last.second}, azimuth=${last.third}")
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.e("CalculationVM", "Error extracting solar data: ${e.message}")
                }
            }
        }
    }

    // State: production per roof
    var roofProductions             = mutableStateOf<List<RoofProduction>>(emptyList())
        private set
    // State: summary per roof
    var roofSummaries               = mutableStateOf<List<RoofSummary>>(emptyList())
        private set

    // Snow fraction state: 0 = no snow, 1 = full blockage
    var currentSnow = mutableStateOf<Double?>(0.0)

    // Panel selection
    val allPanels     = PanelsRepository.panelList
    var selectedPanel = mutableStateOf<SolarPanel>(PanelsRepository.getDefaultPanel())
        private set

    // PVGIS year range
    private val startYear = 2020
    private val endYear   = 2020

    // Application context for repository
    private val ctx get() = getApplication<Application>()

    /**
     * Runs production calculations for each roof in the profile
     * and updates state for various time intervals.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun calculatePerRoof(profileName: String) {
        // 1) Load profile by name
        val profile = ProfilesRepository
            .loadProfiles(ctx)
            .firstOrNull { it.name == profileName }
            ?: run {
                errorMessage.value = "Profile not found: $profileName"
                return
            }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 2) Fetch PVGIS JSON data
                val json = PvgisApi.fetchSolarData(
                    profile.latitude,
                    profile.longitude,
                    startYear,
                    endYear
                )

                // 3) Fetch hourly forecast enriched with sun altitude
                val forecast = own_refactoring_SolarCalculationRepository
                    .fetchHourlyForecastWithSun(
                        profile.latitude,
                        profile.longitude,
                        json
                    )

                // 4) Calculate hourly production per roof with tilt/orientation adjustment
                val perRoofResults = profile.roofs.map { roof ->
                    val hourlyList = own_refactoring_SolarCalculationRepository
                        .calculateHourlyProductionList(
                            forecast     = forecast,
                            roof         = roof,
                            panel        = profile.panelType,
                            snowFraction = currentSnow.value ?: 0.0,
                            lat          = profile.latitude,
                            lon          = profile.longitude
                        )
                    val totalWh = hourlyList.sumOf { it.productionW }
                    RoofProduction(
                        roofId  = roof.fid,
                        hourly  = hourlyList,
                        totalWh = totalWh
                    )
                }

                // 5) Summarize total production per roof
                val summaries = perRoofResults.map {
                    RoofSummary(
                        roofId  = it.roofId,
                        totalWh = it.totalWh
                    )
                }

                // 6) Flatten hourly lists across all roofs
                val flattened = perRoofResults.flatMap { it.hourly }

                // 7) Summarize production for: remainder of today, tomorrow, day after tomorrow
                val (sumRest, sumTomorrow, sumDayAfter) = summarizeProduction(flattened)

                // New: calculate sum for the next hour
                val now          = Date()
                val oneHourLater = Date(now.time + 60 * 60 * 1000)
                val sumNextHour = flattened.asSequence()
                    .mapNotNull { entry ->
                        sdfUtc.parse(entry.time)
                            ?.takeIf { !it.before(now) && it.before(oneHourLater) }
                            ?.let { entry.productionW }
                    }
                    .sum()

                // 8) Update UI state on main thread
                withContext(Dispatchers.Main) {
                    roofProductions.value       = perRoofResults
                    roofSummaries.value         = summaries
                    hourlyProductionList.value  = flattened

                    nextHourProductionNY.value       = sumNextHour
                    productionRestOfDay.value        = sumRest
                    productionTomorrow.value         = sumTomorrow
                    productionDayAfterTomorrow.value = sumDayAfter

                    // 9) Log per-roof and grand total
                    summaries.forEach { summary ->
                        Log.d(
                            "CalculationVM",
                            "Roof ${summary.roofId}: total=${summary.totalWh} Wh"
                        )
                    }
                    val grandTotal = summaries.sumOf { it.totalWh }
                    Log.d(
                        "CalculationVM",
                        "Total production all roofs: $grandTotal Wh"
                    )
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorMessage.value = e.message ?: "Error during per-roof calculation"
                }
            }
        }
    }

    /**
     * Updates all mutable state values on the main thread.
     */
    private suspend fun updateUiStates(
        avgProd: Double,
        currentHSun: Double?,
        productionList: List<HourlyProduction>,
        sumRest: Double,
        sumTomorrow: Double,
        sumDayAfter: Double
    ) = withContext(Dispatchers.Main) {
        averageDailyProduction.value     = avgProd
        currentHSun?.let { hSunValue.value = it }
        iClearValue.value                = hSunValue.value
            ?.let { own_refactoring_SolarCalculationRepository.computeIClear(it) }
        nextHourProductionNY.value       = productionList.firstOrNull()?.productionW
        productionRestOfDay.value        = sumRest
        productionTomorrow.value         = sumTomorrow
        productionDayAfterTomorrow.value = sumDayAfter
        hourlyProductionList.value       = productionList

        // Logging summary for overview
        Log.d("CalculationVM", "Updated ${'$'}{productionList.size} hours of data")
        Log.d("CalculationVM", "Next hour = ${'$'}{nextHourProductionNY.value} W, Rest of day = ${'$'}{sumRest} Wh")
        Log.d("CalculationVM", "Tomorrow = ${'$'}{productionTomorrow.value} Wh")
        Log.d("CalculationVM", "Day after tomorrow = ${'$'}{productionDayAfterTomorrow.value} Wh")

        productionList.forEach { entry ->
            Log.d("CalculationVM",
                "[${entry.time}] CF=${"%.1f".format(entry.cloudFraction)}, " +
                        "T=${"%.1f".format(entry.airTemperature)}, " +
                        "H_sun=${"%.1f".format(entry.hSun)}, " +
                        "P=${"%.1f".format(entry.productionW)} W"
            )
        }
    }

    // Displays error messages on the main thread
    private suspend fun showError(message: String) = withContext(Dispatchers.Main) {
        errorMessage.value = message
    }

    // Helper: returns local midnight plus specified days ahead
    private fun midnight(daysAhead: Int = 0): Date = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, daysAhead)
    }.time

    // Summarizes productionList over three intervals: rest of today, tomorrow, day after tomorrow
    private fun summarizeProduction(
        productionList: List<HourlyProduction>
    ): Triple<Double, Double, Double> {
        val now    = Date()
        val ranges = listOf(
            now to midnight(1),
            midnight(1) to midnight(2),
            midnight(2) to midnight(3)
        )

        val sums = ranges.map { (start, end) ->
            productionList.asSequence()
                .mapNotNull { entry ->
                    sdfUtc.parse(entry.time)
                        ?.takeIf { !it.before(start) && it.before(end) }
                        ?.let { entry.productionW }
                }
                .sum()
        }

        return Triple(sums[0], sums[1], sums[2])
    }
}



