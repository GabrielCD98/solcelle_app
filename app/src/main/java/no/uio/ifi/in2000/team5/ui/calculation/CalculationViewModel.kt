package no.uio.ifi.in2000.team5.ui.calculation

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import no.uio.ifi.in2000.team5.data.avarages.WeatherRepo
import no.uio.ifi.in2000.team5.data.frost.FrostRepo
import no.uio.ifi.in2000.team5.data.remote.PVGISRepo
import no.uio.ifi.in2000.team5.data.repository.PanelsRepository
import no.uio.ifi.in2000.team5.data.repository.ProfilesRepository
import no.uio.ifi.in2000.team5.data.repository.SolarCalculationRepo
import no.uio.ifi.in2000.team5.model.locationForecastResponse.HourlyProduction
import no.uio.ifi.in2000.team5.model.sun.SolarPositionLogger
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

//Holds hourly production and total energy output for a single roof.
data class RoofProduction(
    val roofId: Int,
    val hourly: List<HourlyProduction>,
    val totalWh: Double
)

// Small classes for roof summary
data class RoofSummary(
    val roofId: Int,
    val totalWh: Double
)

// Holds average daily production for a roof
data class RoofAnnualSummary(
    val roofId: Int,
    val averageDailyWh: Double
)

// Holds name and power consumption for a load option
data class LoadOption(
    val name: String,
    val powerW: Int
)

// ViewModel for solar energy calculations
class CalculationViewModel @JvmOverloads constructor(
    application: Application,
    private val frostRepo: FrostRepo = FrostRepo(),
    private val weatherRepo: WeatherRepo = WeatherRepo()
) : AndroidViewModel(application) {

    // Pars for UTC timestamps
    private val sdfUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    // State variables for error messages and computed values
    private var errorMessage = mutableStateOf<String?>(null)
    var averageDailyProduction = mutableStateOf<Double?>(null)
    var nextHourProductionNY = mutableStateOf<Double?>(null)
    var productionRestOfDay = mutableStateOf<Double?>(null)
    var productionTomorrow = mutableStateOf<Double?>(null)
    var productionDayAfterTomorrow = mutableStateOf<Double?>(null)
    private var hourlyProductionList = mutableStateOf<List<HourlyProduction>>(emptyList())
    private var sunDataList: List<Triple<String, Double, Double>> = emptyList()
    var roofAnnualSummaries = mutableStateOf<List<RoofAnnualSummary>>(emptyList())
    var averageAnnualProduction = mutableStateOf<Double?>(null)
    var loadDurations = mutableStateOf<List<Pair<LoadOption, Double>>>(emptyList())
        private set

    // To calculate what we can do with estimated power production
    private val loadOptions = listOf(
        LoadOption("LED-lys", 10),
        LoadOption("Kjøleskap", 100),
        LoadOption("Mobil­lading", 10),
        LoadOption("Laptop", 60),
        LoadOption("Vannpumpe", 200),
        LoadOption("TV", 100),
        LoadOption("Kaffetrakter", 1200),
        LoadOption("Mikrobølgeovn", 800)
    )

    // Reset existing data when a new profile loads
    fun resetProductionData() {
        nextHourProductionNY.value = null
        productionRestOfDay.value = null
        productionTomorrow.value = null
        productionDayAfterTomorrow.value = null
        averageAnnualProduction.value = null
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val lat = 59.91  // Oslo
                val lon = 10.75

                // Fetch PVGIS data from 2019
                val json = PVGISRepo.fetchSolarData(
                    lat = lat,
                    lon = lon,
                    startYear = 2019,
                    endYear = 2019
                )

                // Iterate through each hourly entry and extract time, H_sun, and azimuth
                val hourlyArray = json.getJSONObject("outputs").getJSONArray("hourly")
                sunDataList =
                    (0 until hourlyArray.length()).mapNotNull { i ->
                        val entry = hourlyArray.getJSONObject(i)
                        val rawTime = entry.getString("time")
                        // Convert to ISO-8601 format: YYYY-MM-DDTHH:00:00Z
                        val year = rawTime.substring(0, 4)
                        val month = rawTime.substring(4, 6)
                        val day = rawTime.substring(6, 8)
                        val hour = rawTime.substring(9, 11)
                        val isoTime = "${year}-${month}-${day}T${hour}:00:00Z"

                        // Extract H_sun value, skip if missing (NaN)
                        val hSun = entry.optDouble("H_sun", Double.NaN).takeIf { !it.isNaN() }
                            ?: return@mapNotNull null

                        // Compute sun azimuth for this timestamp and location
                        val azimuth = SolarPositionLogger.getAzimuth(isoTime, lat, lon)

                        Triple(isoTime, hSun, azimuth)
                    }

                // Switch to Main thread to update UI/log the results
                withContext(Dispatchers.Main) {
                    Log.d("CalculationVM", "Sun data entries: ${sunDataList.size}")
                    if (sunDataList.isNotEmpty()) {
                        val first = sunDataList.first()
                        val last = sunDataList.last()
                        Log.d(
                            "CalculationVM",
                            "First: time=${first.first}, H_sun=${first.second}, azimuth=${first.third}"
                        )
                        Log.d(
                            "CalculationVM",
                            "Last: time=${last.first}, H_sun=${last.second}, azimuth=${last.third}"
                        )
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
    var roofProductions = mutableStateOf<List<RoofProduction>>(emptyList())
        private set

    // State: summary per roof
    var roofSummaries = mutableStateOf<List<RoofSummary>>(emptyList())
        private set

    // Snow fraction state: 0 = no snow, 1 = full blockage
    private var currentSnow = mutableStateOf<Double?>(0.0)

    // Panel selection
    var selectedPanel = mutableStateOf(PanelsRepository.getDefaultPanel())
        private set

    // PVGIS year range
    private val startYear = 2020
    private val endYear = 2020


    // Application context for repository
    private val ctx get() = getApplication<Application>()


    //    Runs production calculations for each roof in the profile
//    * and updates state for various time intervals.
    fun calculatePerRoof(profileName: String) {
        // Load profile by name
        val profile = ProfilesRepository
            .loadProfiles(ctx)
            .firstOrNull { it.name == profileName }
            ?: run {
                errorMessage.value = "Profile not found: $profileName"
                return
            }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Fetch PVGIS JSON data
                val json = PVGISRepo.fetchSolarData(
                    profile.latitude,
                    profile.longitude,
                    startYear,
                    endYear
                )

                // Fetch hourly forecast enriched with sun altitude
                val forecast = SolarCalculationRepo
                    .fetchHourlyForecastWithSun(
                        profile.latitude,
                        profile.longitude,
                        json
                    )

                // Calculate hourly production per roof with tilt/orientation adjustment
                val perRoofResults = profile.roofs.map { roof ->
                    val hourlyList = SolarCalculationRepo
                        .calculateHourlyProductionList(
                            forecast = forecast,
                            roof = roof,
                            panel = profile.panelType,
                            snowFraction = currentSnow.value ?: 0.0,
                            lat = profile.latitude,
                            lon = profile.longitude
                        )
                    val totalWh = hourlyList.sumOf { it.productionW }
                    RoofProduction(
                        roofId = roof.fid,
                        hourly = hourlyList,
                        totalWh = totalWh
                    )
                }

                // Summarize total production per roof
                val summaries = perRoofResults.map {
                    RoofSummary(
                        roofId = it.roofId,
                        totalWh = it.totalWh
                    )
                }

                // Flatten hourly lists across all roofs
                val flattened = perRoofResults.flatMap { it.hourly }

                // Summarize production for: remainder of today, tomorrow, day after tomorrow
                val (sumRest, sumTomorrow, sumDayAfter) = summarizeProduction(flattened)

                // New: calculate sum for the next hour
                val now = Date()
                val oneHourLater = Date(now.time + 60 * 60 * 1000)
                val sumNextHour = flattened.asSequence()
                    .mapNotNull { entry ->
                        sdfUtc.parse(entry.time)
                            ?.takeIf { !it.before(now) && it.before(oneHourLater) }
                            ?.let { entry.productionW }
                    }
                    .sum()

                // Update UI state on main thread
                withContext(Dispatchers.Main) {
                    roofProductions.value = perRoofResults
                    roofSummaries.value = summaries
                    hourlyProductionList.value = flattened

                    nextHourProductionNY.value = sumNextHour
                    productionRestOfDay.value = sumRest
                    productionTomorrow.value = sumTomorrow
                    productionDayAfterTomorrow.value = sumDayAfter

                    productionTomorrow.value?.let { totalWh ->
                        loadDurations.value = calculateDurations(totalWh)
                    }

                    //Log per-roof and grand total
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
        val now = Date()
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


    // Calculates average yearly production
    fun loadAnnualAverageForProfile(profileName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val profile = ProfilesRepository
                    .loadProfiles(ctx)
                    .firstOrNull { it.name == profileName }
                    ?: throw IllegalArgumentException("Profile not found: $profileName")

                // checking if city is null
                val city = profile.city
                if (city.isBlank()) {
                    withContext(Dispatchers.Main) {
                        errorMessage.value = "No city given for profile."
                    }
                    return@launch
                }

                // fetching climate data based on city
                val tempDeferred = async { frostRepo.getMeanTemp(city) }
                val cloudDeferred = async { frostRepo.getMeanCloud(city) }
                val snowDeferred = async { frostRepo.getMeanSnow(city) }


                val temps = weatherRepo.getMonthlyData(
                    tempDeferred.await() ?: error("Temp not available for $city")
                )
                val clouds = weatherRepo.getMonthlyData(
                    cloudDeferred.await() ?: error("Sky not available for $city")
                )
                val snows = weatherRepo.getMonthlyData(
                    snowDeferred.await() ?: error("Snø not available for $city")
                )

                require(sunDataList.isNotEmpty()) { "Sun data not loaded" }

                // Daily average per roof
                val results = profile.roofs.map { roof ->
                    val (_, avgDailyWh) =
                        SolarCalculationRepo.calculateAnnualProduction(
                            sunDataList, temps, clouds, snows, roof, profile.panelType
                        )
                    RoofAnnualSummary(
                        roofId = roof.fid,
                        averageDailyWh = avgDailyWh
                    )
                }

                // Total daily average over every roof
                val totalDailyAvg = results.sumOf { it.averageDailyWh }

                withContext(Dispatchers.Main) {
                    roofAnnualSummaries.value = results
                    averageAnnualProduction.value = totalDailyAvg
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorMessage.value = "Could not load yearly average: ${e.message}"
                }
            }
        }
    }

    // Calculates the duration of each load option based on totalWh
    private fun calculateDurations(totalWh: Double): List<Pair<LoadOption, Double>> {
        return loadOptions.map { load ->
            val hours = totalWh / load.powerW
            load to hours
        }
    }
}

