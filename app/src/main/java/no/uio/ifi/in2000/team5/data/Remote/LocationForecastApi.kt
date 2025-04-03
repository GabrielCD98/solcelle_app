package no.uio.ifi.in2000.team5.data.Remote

import no.uio.ifi.in2000.team5.model.LocationForecastResponse.*

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object LocationForecastApi {

    private const val BASE_URL = "https://api.met.no/weatherapi/locationforecast/2.0/compact"

    // MET krever en gyldig User-Agent
    private val client = OkHttpClient()

    suspend fun fetchLocationForecast(lat: Double, lon: Double): LocationForecastResponse {
        val urlString = "$BASE_URL?lat=$lat&lon=$lon"

        val request = Request.Builder()
            .url(urlString)
            .header("User-Agent", "MyApp/1.0 (myemail@example.com)")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Kall mot MET feilet: HTTP ${response.code}")
            }
            val body = response.body?.string()
                ?: throw Exception("Manglende response body fra MET")

            return parseLocationForecastJson(body)
        }
    }

    // Eksempel på en enkel parser med org.json.
    // I praksis anbefales Moshi, Gson eller Kotlinx Serialization.
    private fun parseLocationForecastJson(jsonStr: String): LocationForecastResponse {
        val root = JSONObject(jsonStr)

        val propertiesObj = root.getJSONObject("properties")
        val timeseriesArray = propertiesObj.getJSONArray("timeseries")

        // Bygg en liste over TimeSeries
        val timeSeriesList = mutableListOf<TimeSeries>()
        for (i in 0 until timeseriesArray.length()) {
            val tsObj = timeseriesArray.getJSONObject(i)
            val time = tsObj.getString("time")
            val dataObj = tsObj.getJSONObject("data")
            val instantObj = dataObj.getJSONObject("instant")
            val detailsObj = instantObj.getJSONObject("details")

            val details = InstantDetails(
                air_temperature = detailsObj.optDouble("air_temperature", Double.NaN),
                cloud_area_fraction = detailsObj.optDouble("cloud_area_fraction", Double.NaN),
                relative_humidity = detailsObj.optDouble("relative_humidity", Double.NaN),
                wind_speed = detailsObj.optDouble("wind_speed", Double.NaN),
                wind_from_direction = detailsObj.optDouble("wind_from_direction", Double.NaN),
                air_pressure_at_sea_level = detailsObj.optDouble("air_pressure_at_sea_level", Double.NaN)
            )
            val instant = Instant(details)
            val timeSeriesData = TimeSeriesData(instant)

            timeSeriesList.add(TimeSeries(time, timeSeriesData))
        }

        val properties = Properties(timeSeriesList)
        return LocationForecastResponse(properties)
    }
}