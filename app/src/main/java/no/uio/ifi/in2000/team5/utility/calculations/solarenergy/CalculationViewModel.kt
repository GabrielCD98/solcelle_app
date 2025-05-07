package no.uio.ifi.in2000.team5.utility.calculations.solarenergy

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import no.uio.ifi.in2000.team5.data.Remote.NominatimApi
import no.uio.ifi.in2000.team5.data.Remote.PvgisApi
import no.uio.ifi.in2000.team5.data.repository.PanelsRepository
import no.uio.ifi.in2000.team5.data.repository.own_refactoring_SolarCalculationRepository
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyProduction
import no.uio.ifi.in2000.team5.model.SolarPanel.SolarPanel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class CalculationViewModel : ViewModel() {

    // En gjenbrukbar UTC-parser
    private val sdfUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    // Tilstandsvariabler for feil og beregnede verdier
    var errorMessage = mutableStateOf<String?>(null)
    var averageDailyProduction = mutableStateOf<Double?>(null)
    var hSunValue = mutableStateOf<Double?>(null)
    var iClearValue = mutableStateOf<Double?>(null)
    var nextHourProductionNY = mutableStateOf<Double?>(null)
    var productionRestOfDay = mutableStateOf<Double?>(null)
    var productionTomorrow = mutableStateOf<Double?>(null)
    var productionDayAfterTomorrow = mutableStateOf<Double?>(null)
    var hourlyProductionList = mutableStateOf<List<HourlyProduction>>(emptyList())

    // Verdi for snø: 0 (ingen snø) til 1 (full blokkering)
    var currentSnow = mutableStateOf<Double?>(0.0)

    // Panelvalg
    val allPanels = PanelsRepository.panelList
    var selectedPanel = mutableStateOf<SolarPanel>(PanelsRepository.getDefaultPanel())
        private set

    // Årstall for PVGIS
    private val startYear = 2020
    private val endYear = 2020

    fun selectPanel(panel: SolarPanel) {
        selectedPanel.value = panel
    }

    /** Starter alt: henter koordinater, deretter soldata */
    @RequiresApi(Build.VERSION_CODES.O)
    fun searchAddress(address: String) {
        errorMessage.value = null
        averageDailyProduction.value = null
        hSunValue.value = null
        iClearValue.value = null
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val results = NominatimApi.fetchCoordinates(address)
                if (results.isNotEmpty()) {
                    fetchSolarData(results[0].lat, results[0].lon)
                } else {
                    showError("Ingen koordinater funnet.")
                }
            } catch (e: Exception) {
                Log.e("CalculationVM", "Feil ved henting av koordinater", e)
                showError(e.message ?: "Uventet feil")
            }
        }
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun fetchSolarData(lat: Double, lon: Double) {
        Log.d("CalculationVM", "🛰️ fetchSolarData(lat=$lat, lon=$lon) startet")
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 1) Hent PVGIS-data
                val json = PvgisApi.fetchSolarData(lat, lon, startYear, endYear)
                // 2) Gjennomsnittlig daglig produksjon
                val avgProd = own_refactoring_SolarCalculationRepository
                    .calculateAverageDailyProduction(json, selectedPanel.value)

                // 3) Hent og berik prognose-liste (timeliste med H_sun)
                val forecast = own_refactoring_SolarCalculationRepository
                    .fetchHourlyForecastWithSun(lat, lon, json)

                // 4) Bruk første element som "nå"-verdi for H_sun
                val currentHSun = forecast.firstOrNull()?.hSun
                Log.d("CalculationVM", "H_sun nå (fra forecast) = $currentHSun")

                // 5) Beregn timeproduksjon for alle prognosetimer
                val productionList = own_refactoring_SolarCalculationRepository
                    .calculateHourlyProductionList(
                        forecast = forecast,
                        panel = selectedPanel.value,
                        snowFraction = currentSnow.value ?: 0.0
                    )
                Log.d("CalculationVM", "IO: productionList size = ${'$'}{productionList.size}")

                // 6) Summer produksjoner for dag 0,1,2
                val (sumRest, sumTomorrow, sumDayAfter) = summarizeProduction(productionList)

                // 7) Oppdater UI-state
                updateUiStates(avgProd, currentHSun, productionList, sumRest, sumTomorrow, sumDayAfter)
            } catch (e: Exception) {
                Log.e("CalculationVM", "Feil ved henting av solcelledata", e)
                showError(e.message ?: "Feil ved henting av data")
            }
        }
    }


    /** Oppdaterer alle UI-state på Main-tråden */
    private suspend fun updateUiStates(
        avgProd: Double,
        currentHSun: Double?,
        productionList: List<HourlyProduction>,
        sumRest: Double,
        sumTomorrow: Double,
        sumDayAfter: Double
    ) = withContext(Dispatchers.Main) {
        averageDailyProduction.value = avgProd
        currentHSun?.let { hSunValue.value = it }
        iClearValue.value = hSunValue.value?.let { own_refactoring_SolarCalculationRepository.computeIClear(it) }
        nextHourProductionNY.value = productionList.firstOrNull()?.productionW
        productionRestOfDay.value = sumRest
        productionTomorrow.value = sumTomorrow
        productionDayAfterTomorrow.value = sumDayAfter
        hourlyProductionList.value = productionList

        // Sammendrag‐logg
        Log.d("CalculationVM", "📈 Oppdatert ${productionList.size} timer med data")
        Log.d("CalculationVM", "👉 Next hour = ${nextHourProductionNY.value} W, Rest of day = ${sumRest} Wh")
        Log.d("CalculationVM", "☀️ productionTomorrow = ${productionTomorrow.value} Wh")
        Log.d("CalculationVM", "☁️ over i morgen = ${productionDayAfterTomorrow.value} Wh")

        // Fullstendig logg av hver timeoppføring
        productionList.forEach { entry ->
            Log.d("CalculationVM",
                "[${entry.time}] CF=${"%.1f".format(entry.cloudFraction)}, " +
                        "T=${"%.1f".format(entry.airTemperature)}, " +
                        "H_sun=${"%.1f".format(entry.hSun)}, " +
                        "P=${"%.1f".format(entry.productionW)} W"
            )
        }
    }

    /** Viser feilmelding på Main-tråden */
    private suspend fun showError(message: String) = withContext(Dispatchers.Main) {
        errorMessage.value = message
    }

    /** Returnerer local midnight + X dager */
    private fun midnight(daysAhead: Int = 0): Date = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, daysAhead)
    }.time

    /** Summer productionList over tre døgn-baserte intervaller */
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
                    sdfUtc.parse(entry.time)?.takeIf { !it.before(start) && it.before(end) }?.let { entry.productionW }
                }
                .sum()
        }
        return Triple(sums[0], sums[1], sums[2])
    }
}


