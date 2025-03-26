package no.uio.ifi.in2000.team5.data.metWeather

import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import android.util.Log
import io.ktor.client.call.body
import io.ktor.client.request.get
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource
import no.uio.ifi.in2000.team5.model.*
import no.uio.ifi.in2000.team5.model.FrostLocation.AddressFrostResponse
import no.uio.ifi.in2000.team5.model.FrostLocation.TSeries
import no.uio.ifi.in2000.team5.model.location.AddressLocation

//data from met that is not included in Frost
class MetWeatherDataSource {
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
    suspend fun getSunData(lat: String, lon: String): AddressFrostResponse? {
        //Gets data about the sun/sunrise and solarnoon.disc_centre_elevation can be used to calculate the zenit angle
        val url = "https://api.met.no/weatherapi/sunrise/3.0/sun?lat=${lat}&lon=${lon}&date=2025-03-25&offset= 01:00"
        return try {
            val response: AddressFrostResponse = ktorHttpClient.get(url).body()
            response
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}