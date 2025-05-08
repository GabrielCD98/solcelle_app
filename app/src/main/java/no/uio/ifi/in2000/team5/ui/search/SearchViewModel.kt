package no.uio.ifi.in2000.team5.ui.search

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mapbox.geojson.Point
import com.mapbox.search.autofill.AddressAutofill
import com.mapbox.search.autofill.AddressAutofillOptions
import com.mapbox.search.autofill.AddressAutofillSuggestion
import com.mapbox.search.autofill.Query
import com.mapbox.search.common.IsoCountryCode
import com.mapbox.search.common.IsoLanguageCode
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {

    private val addressAutofill = AddressAutofill.create(locationProvider = null)

    var suggestions by mutableStateOf<List<AddressAutofillSuggestion>>(emptyList())
        private set

    var selectedPlace by mutableStateOf<String?>(null)
        private set
    // contains info about the selected place
    var selectedPlace2 by mutableStateOf<LocationInfo?>(null)
        private set


    private val addressAutofillOptions = AddressAutofillOptions(
        language = IsoLanguageCode("no"),
        countries = listOf(IsoCountryCode("no"))
    )

    fun onQueryChange(queryText: String) {
        if (queryText.length < 2) {
            suggestions = emptyList()
            return
        }

        viewModelScope.launch {
            val query = Query.create(queryText)
            val response = addressAutofill.suggestions(query!!, addressAutofillOptions)
            if (response.isValue) {
                suggestions = response.value.orEmpty()
            }
        }
    }

    fun onSuggestionSelect(suggestion: AddressAutofillSuggestion) {
        viewModelScope.launch {
            val result = addressAutofill.select(suggestion)
            result.onValue { place ->
                selectedPlace = "$place"
                selectedPlace2 = suggestion.toLocationInfo(place.coordinate)
                suggestions = emptyList()
            }
        }
    }
}

fun AddressAutofillSuggestion.toLocationInfo(p: Point): LocationInfo {
    // 1) Street + house number
    val addressName = this.name

    val latitude  = p.latitude()
    val longitude = p.longitude()

    // 3) formattedAddress is like "Kirkeveien 81, 0361 Oslo, Norge"
    //    split on commas and pick the 2nd segment
    val parts = this.formattedAddress
        .split(",")
        .map(String::trim)
    val postalCity = parts.getOrNull(1) ?: ""

    // 4) Split "0361 Oslo" into ["0361","Oslo"]
    val postalCode = postalCity.substringBefore(" ", missingDelimiterValue = "")
    val city       = postalCity.substringAfter(" ", missingDelimiterValue = "")

    return LocationInfo(
        addressName = addressName,
        latitude    = latitude,
        longitude   = longitude,
        city        = city,
        postalCode  = postalCode
    )
}

