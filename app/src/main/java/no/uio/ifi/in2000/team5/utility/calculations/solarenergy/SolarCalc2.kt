package no.uio.ifi.in2000.team5.utility.calculations.solarenergy// package no.uio.ifi.in2000.mathibla.apitestv2.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import no.uio.ifi.in2000.team5.data.Remote.NominatimApi

import no.uio.ifi.in2000.team5.data.Remote.PvgisApi
import no.uio.ifi.in2000.team5.data.repository.LocationForecastRepository
import no.uio.ifi.in2000.team5.data.repository.PanelsRepository
import no.uio.ifi.in2000.team5.model.SolarPanel.*
import org.json.JSONObject

class DataViewModel : ViewModel() {

    // Tilstandsvariabler for feil, produksjon, H_sun og I_clear
    var errorMessage = mutableStateOf<String?>(null)
    var averageDailyProduction = mutableStateOf<Double?>(null)
    var hSunValue = mutableStateOf<Double?>(null)
    var iClearValue = mutableStateOf<Double?>(null)
    var cloudFractionValue = mutableStateOf<Double?>(null)
    var incomingSolarEnergy = mutableStateOf<Double?>(null)
    var nextHourProduction = mutableStateOf<Double?>(null)
    var tempNextHour = mutableStateOf<Double?>(null)

    //Midlertidlig satt til 0.
    //Verdi på 0 (snør ikke) til 1 (snør så mye at alt lys blir blokkert.)
    var currentSnow = mutableStateOf<Double?>(0.0)

    // Liste over paneler og valgt panel
    val allPanels = PanelsRepository.panelList
    var selectedPanel = mutableStateOf<SolarPanel>(PanelsRepository.getDefaultPanel())
        private set

    // Hardkodede årstall for PVGIS
    private val startYear = 2020
    private val endYear = 2020

    fun selectPanel(panel: SolarPanel) {
        selectedPanel.value = panel
    }

    /**
     * Starter prosessen med å hente koordinater og deretter solcelledata.
     */
    fun searchAddress(address: String) {
        errorMessage.value = null
        averageDailyProduction.value = null
        hSunValue.value = null
        iClearValue.value = null
        fetchCoordinates(address)
    }

    private fun fetchCoordinates(address: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val results = NominatimApi.fetchCoordinates(address)
                if (results.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        errorMessage.value = "Ingen koordinater funnet for adressen."
                    }
                } else {
                    val lat = results[0].lat
                    val lon = results[0].lon
                    fetchSolarData(lat, lon)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorMessage.value = "Feil ved henting av koordinater: ${e.message}"
                }
            }
        }
    }


    // ser på hvordan du skal definere timen i denne apien.
    private fun fetchSolarData(lat: Double, lon: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val jsonObj = PvgisApi.fetchSolarData(lat, lon, startYear, endYear)
                parseAndCalculate(jsonObj)
                val hSun = getHSunAtTimeFromJson(jsonObj)
                withContext(Dispatchers.Main) {
                    if (hSun != null) {
                        hSunValue.value = hSun
                        iClearValue.value = computeIClear(hSun)
                    } else {
                        errorMessage.value = "Fant ingen H_sun for tidspunktet."
                    }
                }
                // Etter at vi har hentet PVGIS-data, henter vi skydekke fra MET
                fetchForecastData(lat, lon)
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorMessage.value = "Feil ved henting av solcelledata: ${e.message}"
                }
            }
        }
    }

    private fun fetchForecastData(lat: Double, lon: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val forecastData = LocationForecastRepository.getForecastData(lat, lon)
                withContext(Dispatchers.Main) {
                    if (forecastData != null) {
                        cloudFractionValue.value = forecastData.cloudFraction
                        tempNextHour.value = forecastData.airTemperature
                        computeGi()
                    } else {
                        errorMessage.value = "Forecastdata mangler."
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorMessage.value = "Feil ved henting av forecastdata: ${e.message}"
                }
            }
        }
    }

    /**
     * Parser JSON og beregner produksjon ut fra det valgte panelet.
     */
    private suspend fun parseAndCalculate(jsonObj: JSONObject) {
        val outputs = jsonObj.getJSONObject("outputs")
        val hourlyArray = outputs.getJSONArray("hourly")

        val panel = selectedPanel.value
        val panelArea = panel.area
        val efficiency = panel.efficiency
        val gamma = panel.gamma
        val tRef = panel.Tref

        val dailyMap = mutableMapOf<String, Double>()

        for (i in 0 until hourlyArray.length()) {
            val item = hourlyArray.getJSONObject(i)
            val timeStr = item.getString("time")  // Format: "yyyyMMdd:HHmm"
            val day = timeStr.substring(0, 8)

            val gi = item.optDouble("G(i)", 0.0)
            val t2m = item.optDouble("T2m", tRef)

            // Produksjonsformel: P = area * G(i) * efficiency * (1 + gamma*(T2m - Tref))
            val production = panelArea * gi * efficiency * (1 + gamma * (t2m - tRef))
            dailyMap[day] = dailyMap.getOrDefault(day, 0.0) + production
        }

        val average = if (dailyMap.isNotEmpty()) dailyMap.values.average() else 0.0

        withContext(Dispatchers.Main) {
            averageDailyProduction.value = average
        }
    }

    /**
     * Lager en streng for nåværende dato og time med fast år 2020.
     *
     * Format: "yyyyMMdd:HH" – f.eks. 27. mars kl. 19 blir "20200327:19"
     */
    private fun getCurrentDateHourString(): String {
        val calendar = java.util.Calendar.getInstance()
        val month = (calendar.get(java.util.Calendar.MONTH) + 1).toString().padStart(2, '0')
        val day = calendar.get(java.util.Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
        return "2020$month$day:$hour"
    }

    /**
     * Henter ut H_sun-verdi (solhøyde) for nåværende tidspunkt fra JSON-objektet.
     * Bruker dato og time hentet fra getCurrentDateHourString().
     *
     * @return H_sun-verdi (i grader) eller null dersom tidspunktet ikke finnes.
     */
    private fun getHSunAtTimeFromJson(jsonObj: JSONObject): Double? {
        val currentDateHour = getCurrentDateHourString() // f.eks. "20200327:19"
        val outputs = jsonObj.getJSONObject("outputs")
        val hourlyArray = outputs.getJSONArray("hourly")

        for (i in 0 until hourlyArray.length()) {
            val item = hourlyArray.getJSONObject(i)
            val timeStr = item.getString("time") // eksempel: "20200101:1111"
            // Ta ut de første 11 tegnene, som forventes å være i formatet "yyyyMMdd:HH"
            val dateHourFromJson = timeStr.substring(0, 11)
            if (dateHourFromJson == currentDateHour) {
                return item.optDouble("H_sun", Double.NaN)
            }
        }
        return null
    }

    /**
     * Beregner I_clear basert på H_sun (solhøyde).
     * Formelen: I_clear = I_0 * cos(zenAngle) * e^(-k*m),
     * hvor zenAngle = 90 - hSun, m = 1/cos(zenAngle).
     */
    private fun computeIClear(hSun: Double): Double {
        val zenAngle = 90.0 - hSun
        if (zenAngle <= 0.0) {
            // Dersom solen er under eller på horisonten, sett I_clear = 0
            return 0.0
        }

        // Konstanter
        val solarConstant = 1361.0 // W/m²
        val k = 0.14              // atmosfærisk koeffisient

        // cos(zenAngle) i radianer
        val cosZen = kotlin.math.cos(Math.toRadians(zenAngle))
        if (cosZen <= 0) {
            return 0.0
        }

        // Luftmasse m = 1 / cos(zenAngle)
        val m = 1.0 / cosZen

        // e^(-k*m)
        val expFactor = kotlin.math.exp(-k * m)

        // Klar himmel-irradians
        return solarConstant * cosZen * expFactor
    }

    // Beregner GI basert på I_clear og skydekke,
    // TIL SENERE: LEGG TIL SNØ
    private fun computeGi() {
        val iClear = iClearValue.value
        val cloudFraction = cloudFractionValue.value

        if (iClear != null && cloudFraction != null) {
            // Konverterer skydekke fra prosent til desimal (f.eks. 30% -> 0.30)
            val cloudFractionDecimal = cloudFraction / 100.0
            // Beregn effektiv innkommende solenergi (Gi)
            val Gi = iClear * (1 - cloudFractionDecimal)
            // Oppdater tilstandsvariabelen med Gi
            incomingSolarEnergy.value = Gi

            computeNextHourProduction()
        }
    }

    // Kalkulerer strømproduksjon for den neste timen basert på GI og temp
    private fun computeNextHourProduction(){
        val gi = incomingSolarEnergy.value ?: 0.0
        val currentTemp = tempNextHour.value!!

        val panel = selectedPanel.value
        val panelArea = panel.area
        val efficiency = panel.efficiency
        val gamma = panel.gamma
        val tRef = panel.Tref

        //snø er basert på en skala fra 0-1, der 1 betyr at det snør så mye at GI er 0
        val effectiveGi = gi * (1 - (currentSnow.value ?: 0.0))

        val production = panelArea * effectiveGi * efficiency * (1 + gamma * (currentTemp - tRef))

        nextHourProduction.value = production
    }
}
