package no.uio.ifi.in2000.team5.data.location

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import no.uio.ifi.in2000.team5.model.location.AddressLocation

/*

*/
class GeoLocDataSource {
    private val ktorHttpClient = HttpClient {
        install(ContentNegotiation) {
            json()
        }

    }
    suspend fun getByAddress(address: String): AddressLocation? {
        return try {
            val url = "https://geocode.maps.co/search?q=${address}&api_key=67dd6a572f8fe334294524sla4d9c08"
            val response: List<AddressLocation> = ktorHttpClient.get(url).body()
            Log.d("geoData","Fetched,${response}")

            // Return the first location if available
            response.first()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

}


