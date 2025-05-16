package no.uio.ifi.in2000.team5.data.remote


import no.uio.ifi.in2000.team5.model.location.NominatimResponse
import org.json.JSONArray
import java.net.URL
import java.net.URLEncoder

object NominatimApi {

    suspend fun fetchCoordinates(address: String): List<NominatimResponse> {
        //URL-encode the address for safe use in the query
        val encodedAddress = URLEncoder.encode(address, "UTF-8")
        val urlString = "https://nominatim.openstreetmap.org/search?q=$encodedAddress&format=json"

        val response = URL(urlString).readText()
        return parseNominatimResponse(response)
    }

    private fun parseNominatimResponse(json: String): List<NominatimResponse> {
        val jsonArray = JSONArray(json)
        val result = mutableListOf<NominatimResponse>()
        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)
            val lat = item.getString("lat").toDouble()
            val lon = item.getString("lon").toDouble()
            result.add(NominatimResponse(lat, lon))
        }
        return result
    }
}