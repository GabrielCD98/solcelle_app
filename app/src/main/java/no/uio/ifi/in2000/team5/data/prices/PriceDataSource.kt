package no.uio.ifi.in2000.team5.data.prices

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team5.model.energy.EnergyPriceEntry
import no.uio.ifi.in2000.team5.model.energy.areaCodes
import io.ktor.client.request.get

class PriceDataSource {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val ktorHttpClient = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }

    }
    suspend fun fetchPrices(place: String):List<EnergyPriceEntry>?{
        //energy prices for a given area 10.04.25.
        return try {
            val area = areaCodes()[place]
            val url = "https://www.hvakosterstrommen.no/api/v1/prices/2025/04-10_${area}.json"
            val res: List<EnergyPriceEntry> = ktorHttpClient.get(url).body()

            res
        } catch (e:Exception){
            println(e.message)
            null
        }
    }
}















