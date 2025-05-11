package no.uio.ifi.in2000.team5.data.prices

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team5.model.energy.ApiResponse

class SampleEnergyDataSrc {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val ktorHttpClient = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }
    }

    suspend fun fetchEnergyData(place: String): ApiResponse? {
        return try {

            val url = "https://api.tadata.no/energy-data/v0/price-areas/${place}?dataset=consumption_per_group_mba_hour&startDate=2025-03-01T23:00:00%2B02:00&endDate=2025-04-01&consumptionGroup=household"
            val res: ApiResponse = ktorHttpClient.get(url) {
                headers {
                    append("Tadata-Api-Key", "6e71049e-67d5-429c-927b-dd9cf1dc6d88")
                    append("Tadata-Client-Id", "amalieaas00@gmail.com")
                    append("Tadata-Forward-To", "elhub")  // optional, if needed
                }
            }.body()
            res
        } catch (e: Exception) {
            println(e.message)
            null
        }
    }
}
