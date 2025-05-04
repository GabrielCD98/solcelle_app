package no.uio.ifi.in2000.team5
import android.net.http.HttpResponseCache.install
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType.Application.Json
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.date.Month
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team5.data.avarages.MonthlyData
import no.uio.ifi.in2000.team5.data.avarages.WeatherData
import no.uio.ifi.in2000.team5.data.avarages.WeatherRepo
import no.uio.ifi.in2000.team5.data.avarages.mapV0ResponseToWeatherData
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource
import no.uio.ifi.in2000.team5.data.frost.FrostRepo
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource
import no.uio.ifi.in2000.team5.model.frostV0Response.V0Observation
import no.uio.ifi.in2000.team5.model.frostV0Response.V0ObservationResponse
import no.uio.ifi.in2000.team5.model.frostV0Response.V0Series
import org.junit.Test
import org.junit.Assert.*
import java.time.LocalDate

class TestWeatherRepoV0 {
    @Test
    fun testMonthlyAggregator() {
        // ARRANGE
        val v0 = V0ObservationResponse(
            data = listOf(
                V0Series(
                    sourceId = "S1:0",
                    referenceTime = "2024-03-17T00:00:00.000Z",
                    observations = listOf(
                        V0Observation(
                            elementId = "mean(air_temperature P1D)",
                            value = 5.5,
                            unit = "degC",
                            timeOffset = "PT0H",
                            timeResolution = "P1D",
                            qualityCode = 0
                        ),
                        V0Observation(
                            elementId = "mean(air_temperature P1D)",
                            value = -999.9,
                            unit = "degC",
                            timeOffset = "PT6H",
                            timeResolution = "P1D",
                            qualityCode = 1   // should be filtered out
                        )
                    )
                )
            )
        )

        //ACT
        val mapped: List<WeatherData> = mapV0ResponseToWeatherData(v0)

        //ASSERT
        assertEquals(1, mapped.size)
        val wd = mapped[0]
        assertEquals(LocalDate.of(2024, 3, 17), wd.date)
        assertEquals(5.5, wd.value, 0.0001)
    }
    @Test
    fun getTemp() = runBlocking {
        // ARRANGE
        val mockEngine = MockEngine { request ->
            when {
                // 1) geocode endpoint
                request.url.toString().startsWith("https://geocode.maps.co") -> respond(
                    // must be a valid JSON array of AddressLocation
                    content = """
            [
              {
                "place_id":1,"licence":"n/a","osm_type":"node","osm_id":1,
                "boundingbox":["","","",""],"lat":"60.0","lon":"5.0",
                "display_name":"Oslo","class":"place","type":"city","importance":0.5
              }
            ]
          """.trimIndent(),
                    status = HttpStatusCode.OK,
                    headers = headersOf("Content-Type", "application/json")
                )

                // 2) nearest‐station endpoint
                request.url.toString().contains("/locations/v0.jsonld") -> respond(
                    """
          {
            "@type":"LocationListResponse",
            "data":[{"id":"SNTEST"}]
          }
          """.trimIndent(),
                    status = HttpStatusCode.OK,
                    headers = headersOf("Content-Type","application/json")
                )

                // 3) observations endpoint
                request.url.toString().contains("/observations/v0.jsonld") -> respond(
                    """
          {
            "@type":"ObservationResponse",
            "data":[
              {
                "sourceId":"SNTEST:0",
                "referenceTime":"2024-01-01T00:00:00.000Z",
                "observations":[
                  {
                    "elementId":"mean(air_temperature P1D)",
                    "value":12.3,
                    "unit":"degC",
                    "timeOffset":"PT0H",
                    "timeResolution":"P1D",
                    "qualityCode":0
                  }
                ]
              }
            ]
          }
          """.trimIndent(),
                    status = HttpStatusCode.OK,
                    headers = headersOf("Content-Type","application/json")
                )

                else -> error("Unexpected URL: ${request.url}")
            }
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val geoSource   = GeoLocDataSource(client)
        val frostSource = FrostDataSource(client)
        val repo        = FrostRepo(frostSource, geoSource)

        // ACT
        val daily: List<WeatherData>? = repo.getMeanTemp("Oslo")

        // ASSERT
        assertNotNull(daily)
        assertEquals(1, daily!!.size)
        assertEquals(LocalDate.of(2024,1,1), daily[0].date)
        assertEquals(12.3, daily[0].value, 0.0001)
    }
}