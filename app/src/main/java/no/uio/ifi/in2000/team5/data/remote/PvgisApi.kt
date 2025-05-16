package no.uio.ifi.in2000.team5.data.remote



import org.json.JSONObject
import java.net.URL

object PvgisApi {
    private const val baseSolarUrl = "https://re.jrc.ec.europa.eu/api/v5_2/seriescalc"

    suspend fun fetchSolarData(
        lat: Double,
        lon: Double,
        startYear: Int,
        endYear: Int
    ): JSONObject {
        val urlString = "$baseSolarUrl?lat=$lat&lon=$lon&startyear=$startYear&endyear=$endYear&outputformat=json"
        val response = URL(urlString).readText()
        return JSONObject(response)
    }
}