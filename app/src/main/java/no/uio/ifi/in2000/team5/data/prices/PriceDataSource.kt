package no.uio.ifi.in2000.team5.data.prices

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team5.model.energy.EnergyPriceEntry
import no.uio.ifi.in2000.team5.model.energy.areaCodes
import io.ktor.client.request.get
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class PriceDataSource {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val ktorHttpClient = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }

    }

    suspend fun fetchPrices(place: String): List<EnergyPriceEntry>? {
        // 1) If the user passed “NO1” or “NO2”, use it directly; otherwise do the name→code lookup:
        val code = if (place.matches(Regex("NO\\d"))) {
            place                           // already a code
        } else {
            areaCodes()[place] ?: return null
        }

        // 2) Build today’s URL as before
        val today = LocalDate.now()
        val year = today.year.toString()
        val monthDay = today.format(DateTimeFormatter.ofPattern("MM-dd"))
        val url = "https://www.hvakosterstrommen.no/api/v1/prices/$year/${monthDay}_$code.json"

        // 3) Fetch & deserialize
        return try {
            ktorHttpClient.get(url).body()
        } catch (e: Exception) {
            null
        }
    }
}














