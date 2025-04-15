package no.uio.ifi.in2000.team5.utility.calculations.solarenergy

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
import no.uio.ifi.in2000.team5.data.repository.SolarCalculationRepository
import no.uio.ifi.in2000.team5.model.SolarPanel.*

class CalculationViewModel : ViewModel() {

    // Tilstandsvariabler for feil og beregnede verdier
    var errorMessage = mutableStateOf<String?>(null)
    var averageDailyProduction = mutableStateOf<Double?>(null)
    var hSunValue = mutableStateOf<Double?>(null)
    var iClearValue = mutableStateOf<Double?>(null)
    var cloudFractionValue = mutableStateOf<Double?>(null)
    var incomingSolarEnergy = mutableStateOf<Double?>(null)
    var nextHourProduction = mutableStateOf<Double?>(null)
    var tempNextHour = mutableStateOf<Double?>(null)

    // Verdi for snø: 0 (ingen snø) til 1 (full blokkering av GI)
    var currentSnow = mutableStateOf<Double?>(0.0)

    // Liste over tilgjengelige paneler og valgt panel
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
     * Starter prosessen med å hente koordinater basert på adresse
     * og deretter hente solcelledata.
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

    private fun fetchSolarData(lat: Double, lon: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val jsonObj = PvgisApi.fetchSolarData(lat, lon, startYear, endYear)
                // Kalkuler daglig produksjon via repository
                val avgProd = SolarCalculationRepository.calculateAverageDailyProduction(jsonObj, selectedPanel.value)
                val hSun = SolarCalculationRepository.getHSunFromJson(jsonObj)
                withContext(Dispatchers.Main) {
                    averageDailyProduction.value = avgProd
                    if (hSun != null) {
                        hSunValue.value = hSun
                        iClearValue.value = SolarCalculationRepository.computeIClear(hSun)
                    } else {
                        errorMessage.value = "Fant ingen H_sun for tidspunktet."
                    }
                }
                // Hent forecast-data (f.eks. skydekke og temperatur)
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

                        if (iClearValue.value != null && cloudFractionValue.value != null) {
                            val incoming = SolarCalculationRepository.computeIncomingSolarEnergy(
                                iClearValue.value!!,
                                cloudFractionValue.value!!
                            )
                            incomingSolarEnergy.value = incoming

                            if (tempNextHour.value != null) {
                                val production = SolarCalculationRepository.computeNextHourProduction(
                                    incoming,
                                    tempNextHour.value!!,
                                    currentSnow.value ?: 0.0,
                                    selectedPanel.value
                                )
                                nextHourProduction.value = production
                            }
                        }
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
}

