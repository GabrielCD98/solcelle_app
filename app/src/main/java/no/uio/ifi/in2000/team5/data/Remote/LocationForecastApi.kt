package no.uio.ifi.in2000.team5.data.Remote

import android.util.Log
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyForecast
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object LocationForecastApi {
    private const val TAG = "LocationForecastApi"
    private const val BASE_URL = "https://in2000.api.met.no/weatherapi/locationforecast/2.0/compact"
    private val client = OkHttpClient()

    /**
     * Henter time-for-time-prognose og mapper JSON direkte til HourlyForecast.
     */
    suspend fun fetchHourlyForecast(lat: Double, lon: Double): List<HourlyForecast> {
        val url = "$BASE_URL?lat=$lat&lon=$lon"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "MyApp/1.0 (myemail@example.com)")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("MET-API feilet: HTTP ${response.code}")
            }
            val body = response.body?.string()
                ?: throw Exception("Tom respons fra MET-API")

            // Parse properties → timeseries-array
            val root = JSONObject(body)
            val timeseries = root
                .getJSONObject("properties")
                .getJSONArray("timeseries")

            val list = mutableListOf<HourlyForecast>()
            for (i in 0 until timeseries.length()) {
                val ts = timeseries.getJSONObject(i)
                val time = ts.getString("time")
                val details = ts
                    .getJSONObject("data")
                    .getJSONObject("instant")
                    .getJSONObject("details")

                val cloud = details.optDouble("cloud_area_fraction", Double.NaN)
                val temp  = details.optDouble("air_temperature", Double.NaN)

                list += HourlyForecast(time, cloud, temp)
            }

            Log.d(TAG, "Parsed ${list.size} timer fra MET-API")
            return list
        }
    }
}