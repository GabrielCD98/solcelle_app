package no.uio.ifi.in2000.team5.data.frost

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team5.model.FrostLocation.AddressFrostResponse
import no.uio.ifi.in2000.team5.model.frostV0Response.V0LocationListResponse
import no.uio.ifi.in2000.team5.model.frostV0Response.V0ObservationResponse

class FrostDataSource (
    private val ktorHttpClient: HttpClient = HttpClient {
        install(ContentNegotiation) { json(defaultJson) }
        install(Auth) {
            basic {
                credentials {
                    BasicAuthCredentials(
                        username = "6961972c-a884-4425-9a9d-2d3c4a3656da",
                        password = "92a55b1a-7c09-44b7-949f-dac85cb479fa"
                    )
                }
                sendWithoutRequest { true }
            }
        }
    }
){
    private companion object {
        val defaultJson = Json { ignoreUnknownKeys = true }
    }


    suspend fun fetchByCoords(lat: String, lon: String): AddressFrostResponse? {
        return try {
            val url =
                "https://frost-beta.met.no/api/v1/obs/met.no/filter/get?nearest=%7B%22maxdist%22%3A110.0%2C%22maxcount%22%3A1%2C%22points%22%3A%5B%7B%22lon%22%3A${lon}%2C%20%22lat%22%3A${lat}%7D%5D%7D&elementids=air_temperature&time=latest&incobs=true"
            Log.d("DataSource", "Getting data")
            val response: AddressFrostResponse = ktorHttpClient.get(url).body()
            Log.d("DataSource", "Found data")
            response
        } catch (e: Exception) {
            Log.e("DataSource", "Error: ${e.message}")
            e.printStackTrace()
            null
        }
    }
    fun buildNearestStationUrl(lat: Double, lon: Double): String =
        // Build the URL for the nearest temperature station API call
        "https://frost.met.no/locations/v0.jsonld?nearest=%7B%22points%22:%5B%7B%22lat%22:$lat,%22lon%22:$lon%7D%5D,%22maxcount%22:1%7D"

    suspend fun findNearestTempStationId(lat: Double, lon: Double): String? {
        // Build the URL for the nearest temperature station API call
        val url = buildNearestStationUrl(lat, lon)
        val resp = try {
            ktorHttpClient.get(url).body<V0LocationListResponse>()
        } catch (e: Exception) {
            Log.e("DataSource", "Error: ${e.message}")
            e.printStackTrace()
            return null
        }
        return resp.data.firstOrNull()?.id
    }

    //function to build the URL for the mean temperature API call when using v0
    fun buildMeanTempUrl(stationId: String): String {
        // Build the URL for the mean temperature API call
        return "https://frost.met.no/observations/v0.jsonld?sources=$stationId&elements=mean(air_temperature%20P1D)&referencetime=2024-01-01T00:00:00Z/2025-01-01T00:00:00Z"
    }


    suspend fun getMeanAirTemp(stationId: String): V0ObservationResponse? {
        val url = buildMeanTempUrl(stationId)
        return try {
            ktorHttpClient.get(url).body<V0ObservationResponse>()
        } catch (e: Exception) {
            Log.e("DataSource", "Error: ${e.message}")
            e.printStackTrace()
            null
        }
    }
    // Endre get til fecth ved API-kall
    suspend fun getMeanCloudArea(location: String): AddressFrostResponse? {
        //Daily mean cloud cover 01.01.2024 - 01.01.2025
        val url = "https://frost-beta.met.no/api/v1/obs/met.no/filter/get?incobs=true&time=2024-01-01T00%3A00%3A00Z%2F2025-01-01T00%3A00%3A00Z&elementids=mean(cloud_area_fraction%20P1D)&stationmunicipalities=${location}"
        return try {
            val response: AddressFrostResponse = ktorHttpClient.get(url).body()
            response
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    suspend fun getSnowThickness(location: String): AddressFrostResponse? {
        //Daily measured snow thickness 01.01.2024 - 01.01.2025
        val url = "https://frost-beta.met.no/api/v1/obs/met.no/filter/get?incobs=true&time=2024-01-01T00%3A00%3A00Z%2F2025-01-01T00%3A00%3A00Z&elementids=surface_snow_thickness&stationmunicipalities=${location}"
        return try {
            val response: AddressFrostResponse = ktorHttpClient.get(url).body()
            response
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
