package no.uio.ifi.in2000.team5.data.remote

import org.json.JSONObject
import java.net.URL

object PVGISRepo {
    private const val BASESOLARURL = "https://re.jrc.ec.europa.eu/api/v5_2/seriescalc"

    fun fetchSolarData(
        lat: Double,
        lon: Double,
        startYear: Int,
        endYear: Int
    ): JSONObject {
        val urlString =
            "$BASESOLARURL?lat=$lat&lon=$lon&startyear=$startYear&endyear=$endYear&outputformat=json"
        val response = URL(urlString).readText()
        return JSONObject(response)
    }
}