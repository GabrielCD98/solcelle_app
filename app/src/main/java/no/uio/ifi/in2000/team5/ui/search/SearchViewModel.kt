package no.uio.ifi.in2000.team5.ui.search

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mapbox.geojson.Point
import com.mapbox.search.autofill.AddressAutofill
import com.mapbox.search.autofill.AddressAutofillOptions
import com.mapbox.search.autofill.AddressAutofillSuggestion
import com.mapbox.search.autofill.Query
import com.mapbox.search.common.IsoCountryCode
import com.mapbox.search.common.IsoLanguageCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// ViewModel for handling address search and suggestions using Mapbox Address Autofill API.
class SearchViewModel : ViewModel() {
    private val addressAutofill = AddressAutofill.create(locationProvider = null)

    // contains suggestion objects given from the address autofill
    var suggestions by mutableStateOf<List<AddressAutofillSuggestion>>(emptyList())
        private set

    // contains info about the selected place
    var selectedPlace2 by mutableStateOf<LocationInfo?>(null)
        private set

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    // will be passed as argument to the address autofill suggestion function
    private val addressAutofillOptions = AddressAutofillOptions(
        language = IsoLanguageCode("no"), // sets language to Norwegian
        countries = listOf(IsoCountryCode("no")) // limits suggestions to Norwegian addresses
    )

    // gives address suggestion when the user types in the search bar
    fun onQueryChange(queryText: String) {
        // only gives suggestions if query is > 2 characters
        _query.value = queryText
        if (queryText.length < 2) {
            suggestions = emptyList()
            return
        }

        viewModelScope.launch {
            // create a query object from the text
            val query = Query.create(queryText)
            // get suggestions from the address autofill based on query and addressAutofillOptions
            val response = addressAutofill.suggestions(query!!, addressAutofillOptions)
            if (response.isValue) {
                suggestions = response.value.orEmpty()
            }
        }
    }

    // when a suggestion(address) is selected a LocationInfo object is created and saved in the viewModel
    // then its passed to the map screen to navigate to the right address
    fun onSuggestionSelect(suggestion: AddressAutofillSuggestion) {
        viewModelScope.launch {
            val result = addressAutofill.select(suggestion)
            result.onValue { place ->

                selectedPlace2 = suggestion.toLocationInfo(place.coordinate)
                suggestions = emptyList()
            }
        }
    }

    fun resetSearchVM() {
        selectedPlace2 = null
        suggestions = emptyList()
        _query.value = ""
    }

}

// creates locationInfo
fun AddressAutofillSuggestion.toLocationInfo(p: Point): LocationInfo {
    // Street + house number
    val addressName = this.name

    val latitude = p.latitude()
    val longitude = p.longitude()

    // formattedAddress is like "Kirkeveien 81, 0361 Oslo, Norge"
    //    split on commas and pick the 2nd segment
    val parts = this.formattedAddress
        .split(",")
        .map(String::trim)
    Log.d("TAG", "parts: $parts")
    val postalCity = parts.getOrNull(1) ?: ""

    // Split "0361 Oslo" into ["0361","Oslo"]
    val postalCode = postalCity.substringBefore(" ", missingDelimiterValue = "")
    val city = postalCity.substringAfter(" ", missingDelimiterValue = "")

    return LocationInfo(
        addressName = addressName,
        latitude = latitude,
        longitude = longitude,
        city = city,
        postalCode = postalCode
    )
}