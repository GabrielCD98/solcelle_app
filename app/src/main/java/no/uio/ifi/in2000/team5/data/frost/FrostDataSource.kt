package no.uio.ifi.in2000.team5.data.frost

import android.util.Log
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import no.uio.ifi.in2000.team5.model.FrostResponse

class FrostDataSource {
    private val ktorHttpClient = HttpClient {
        install(ContentNegotiation) {
            json()
        }
        install(Auth) {
            basic {
                credentials {
                    BasicAuthCredentials(username = "6961972c-a884-4425-9a9d-2d3c4a3656da", password = "92a55b1a-7c09-44b7-949f-dac85cb479fa")
                }
                sendWithoutRequest { true }
            }
        }
    }

    suspend fun fetchTemperatureData(location:String):FrostResponse? {
        return try {
            //Log.d("FrostAPI","Retreiving data")
            val url = "https://frost-beta.met.no/api/v1/obs/met.no/filter/get?location=${location}&elementids=air_temperature&time=latest&incobs=false"
            val response:FrostResponse?  = ktorHttpClient.get(url) {
                header(HttpHeaders.Accept, ContentType.Application.Json)
            }.body()

            //Log.d("FrostAPI", "Response: $response")
           response
        } catch (e: Exception) {
            e.printStackTrace()
            //Log.e("FrostAPI","${e.message}")
            null
        }
    }
}














