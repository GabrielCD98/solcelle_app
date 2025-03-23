package no.uio.ifi.in2000.team5.data.frost

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

import no.uio.ifi.in2000.team5.model.FrostLocation.AddressFrostResponse

class FrostDataSource {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val ktorHttpClient = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }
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


    suspend fun fetchByCoords(lat: String, lon: String): AddressFrostResponse? {
        return try {
            val url =
                "https://frost-beta.met.no/api/v1/obs/met.no/filter/get?nearest=%7B%22maxdist%22%3A15.0%2C%22maxcount%22%3A1%2C%22points%22%3A%5B%7B%22lon%22%3A${lon}%2C%20%22lat%22%3A${lat}%7D%5D%7D&elementids=air_temperature&time=2025-03-22T00%3A00%3A00Z%2F2025-03-23T12%3A59%3A59Z&incobs=true"
            Log.d("DataSource","Getting data")
            val response: AddressFrostResponse = ktorHttpClient.get(url).body()
            Log.d("DataSource","Found data")
            response
        } catch (e: Exception) {
            Log.e("DataSource","Error: ${e.message}")
            e.printStackTrace()
            null
        }
    }
}



