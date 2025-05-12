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

/**
 * Holder timeproduksjon og total produksjon for én takflate
 */
data class RoofProduction(
    val roofId: Int,
    val hourly: List<HourlyProduction>,
    val totalWh: Double
)

/**
 * Sammenfatning av total produksjon per takflate
 */
data class RoofSummary(
    val roofId: Int,
    val totalWh: Double
)

class CalculationViewModel(
    application: Application
) : AndroidViewModel(application) {

    // A reusable UTC-parser
    private val sdfUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    // State variables for errors and computed values
    // State variables for errors and computed values
    var errorMessage                = mutableStateOf<String?>(null)
    var averageDailyProduction     = mutableStateOf<Double?>(null)
    var hSunValue                   = mutableStateOf<Double?>(null)
    var iClearValue                 = mutableStateOf<Double?>(null)
    var nextHourProductionNY       = mutableStateOf<Double?>(null)
    var productionRestOfDay        = mutableStateOf<Double?>(null)
    var productionTomorrow         = mutableStateOf<Double?>(null)
    var productionDayAfterTomorrow = mutableStateOf<Double?>(null)
    var hourlyProductionList       = mutableStateOf<List<HourlyProduction>>(emptyList())

    // State: produksjon per takflate
    var roofProductions             = mutableStateOf<List<RoofProduction>>(emptyList())
        private set
    // State: oppsummering per takflate
    var roofSummaries               = mutableStateOf<List<RoofSummary>>(emptyList())
        private set

    // Value for snow: 0 (no snow) to 1 (full blockage)
    var currentSnow = mutableStateOf<Double?>(0.0)

    // Panel selection
    val allPanels     = PanelsRepository.panelList
    var selectedPanel = mutableStateOf<SolarPanel>(PanelsRepository.getDefaultPanel())
        private set

    // Years for PVGIS
    private val startYear = 2020
    private val endYear   = 2020

    // Application context for repository calls
    private val ctx get() = getApplication<Application>()

    /**
     * Kjører beregning for hver takflate i profilen,
     * og oppdaterer total produksjon for ulike tidsintervaller.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun calculatePerRoof(profileName: String) {
        // 1) Hent profil
        val profile = ProfilesRepository
            .loadProfiles(ctx)
            .firstOrNull { it.name == profileName }
            ?: run {
                errorMessage.value = "Fant ikke profil: $profileName"
                return
            }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 2) Hent PVGIS-JSON
                val json = PvgisApi.fetchSolarData(
                    profile.latitude,
                    profile.longitude,
                    startYear,
                    endYear
                )

                // 3) Hent forecast med H_sun
                val forecast: List<HourlyForecastWithSun> =
                    own_refactoring_SolarCalculationRepository
                        .fetchHourlyForecastWithSun(
                            profile.latitude,
                            profile.longitude,
                            json
                        )

                // 4) Beregn timeproduksjon per takflate
                val perRoofResults = profile.roofs.map { roof ->
                    val roofArea = roof.panelCount * profile.panelType.area
                    val panelForRoof = profile.panelType.copy(area = roofArea)
                    val hourlyList = forecast.map { entry ->
                        val iClear =
                            own_refactoring_SolarCalculationRepository.computeIClear(entry.hSun)
                        val gi =
                            own_refactoring_SolarCalculationRepository.computeIncomingSolarEnergy(
                                iClear,
                                entry.cloudFraction
                            )
                        val productionW =
                            own_refactoring_SolarCalculationRepository.calculateHourlyProduction(
                                gi,
                                entry.airTemperature,
                                panelForRoof
                            )
                        HourlyProduction(
                            time          = entry.time,
                            cloudFraction = entry.cloudFraction,
                            airTemperature= entry.airTemperature,
                            hSun          = entry.hSun,
                            productionW   = productionW
                        )
                    }
                    val totalWh = hourlyList.sumOf { it.productionW }
                    RoofProduction(
                        roofId  = roof.fid,
                        hourly   = hourlyList,
                        totalWh  = totalWh
                    )
                }

                // 5) Sammendrag per takflate
                val summaries = perRoofResults.map {
                    RoofSummary(
                        roofId  = it.roofId,
                        totalWh = it.totalWh
                    )
                }

                // 6) Agreger timeproduksjon over alle takflater
                val flattened = perRoofResults.flatMap { it.hourly }

                // 7) Oppsummer produksjon i tre intervaller: resten av dagen, i morgen, over i morgen
                val (sumRest, sumTomorrow, sumDayAfter) = summarizeProduction(flattened)

                // Nytt: summer neste time på samme måte som de andre intervallene
                val now           = Date()
                val oneHourLater  = Date(now.time + 60 * 60 * 1000)
                val sumNextHour = flattened.asSequence()
                    .mapNotNull { entry ->
                        sdfUtc.parse(entry.time)
                            ?.takeIf { !it.before(now) && it.before(oneHourLater) }
                            ?.let { entry.productionW }
                    }
                    .sum()

                // 8) Oppdater UI-state på hovedtråden
                withContext(Dispatchers.Main) {
                    roofProductions.value      = perRoofResults
                    roofSummaries.value        = summaries
                    hourlyProductionList.value = flattened

                    nextHourProductionNY.value      = sumNextHour
                    productionRestOfDay.value       = sumRest
                    productionTomorrow.value        = sumTomorrow
                    productionDayAfterTomorrow.value= sumDayAfter

                    // 9) Logging per tak og total
                    summaries.forEach { summary ->
                        Log.d(
                            "CalculationVM",
                            "Tak ${summary.roofId}: total=${summary.totalWh} Wh"
                        )
                    }
                    val grandTotal = summaries.sumOf { it.totalWh }
                    Log.d(
                        "CalculationVM",
                        "Total produksjon alle tak: $grandTotal Wh"
                    )
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorMessage.value = e.message ?: "Feil ved per-tak-beregning"
                }
            }
        }
    }

    /**
     * Hovedmetode som henter PVGIS-data, kjører produksjonsberegninger,
     * og oppdaterer UI-state.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun fetchSolarData(
        lat: Double,
        lon: Double,
        panel: SolarPanel
    ) {
        Log.d("CalculationVM", "Starter fetchSolarData med panel: $panel")
        selectedPanel.value = panel
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val json = PvgisApi.fetchSolarData(lat, lon, startYear, endYear)
                val avgProd = own_refactoring_SolarCalculationRepository.calculateAverageDailyProduction(json, panel)
                val forecast = own_refactoring_SolarCalculationRepository.fetchHourlyForecastWithSun(lat, lon, json)
                val currentHSun = forecast.firstOrNull()?.hSun
                val productionList = own_refactoring_SolarCalculationRepository.calculateHourlyProductionList(
                    forecast = forecast,
                    panel = panel,
                    snowFraction = currentSnow.value ?: 0.0
                )
                val (sumRest, sumTomorrow, sumDayAfter) = summarizeProduction(productionList)
                updateUiStates(avgProd, currentHSun, productionList, sumRest, sumTomorrow, sumDayAfter)
            } catch (e: Exception) {
                showError(e.message ?: "Feil ved henting av data")
            }
        }
    }

    // Oppdaterer alle mutableStateOf-verdier på Main-thread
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

        // Logging for oversikt
        Log.d("CalculationVM", "📈 Oppdatert ${'$'}{productionList.size} timer med data")
        Log.d("CalculationVM", "👉 Neste time = ${'$'}{nextHourProductionNY.value} W, Rest av dag = ${'$'}{sumRest} Wh")
        Log.d("CalculationVM", "☀️ i morgen = ${'$'}{productionTomorrow.value} Wh")
        Log.d("CalculationVM", "☁️ over i morgen = ${'$'}{productionDayAfterTomorrow.value} Wh")

        productionList.forEach { entry ->
            Log.d("CalculationVM",
                "[${entry.time}] CF=${"%.1f".format(entry.cloudFraction)}, " +
                        "T=${"%.1f".format(entry.airTemperature)}, " +
                        "H_sun=${"%.1f".format(entry.hSun)}, " +
                        "P=${"%.1f".format(entry.productionW)} W"
            )
        }
    }

    // Viser feilmelding på Main-thread
    private suspend fun showError(message: String) = withContext(Dispatchers.Main) {
        errorMessage.value = message
    }

    // Hjelpemetode: returnerer lokal midnatt + x dager
    private fun midnight(daysAhead: Int = 0): Date = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, daysAhead)
    }.time

    // Summerer produksjonsliste over tre dagintervaller: resten av i dag, i morgen, dagen etter i morgen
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



