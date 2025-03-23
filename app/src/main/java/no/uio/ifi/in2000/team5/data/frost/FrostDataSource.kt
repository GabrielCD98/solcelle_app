package no.uio.ifi.in2000.team5.data.frost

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
    val json = Json {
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
                "https://frost-beta.met.no/api/v1/obs/met.no/filter/get?nearest=%7B%22maxdist%22%3A7.5%2C%22maxcount%22%3A3%2C%22points%22%3A%5B%7B%22lon%22%3A${lon}%2C%20%22lat%22%3A${lat}%7D%5D%7D&time=latest&incobs=false"
            val response: AddressFrostResponse = ktorHttpClient.get(url).body()
            response
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}



