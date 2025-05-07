package no.uio.ifi.in2000.team5

import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Test
import org.junit.Assert.*
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource
import no.uio.ifi.in2000.team5.model.frostV0Response.V0ObservationResponse
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource
import no.uio.ifi.in2000.team5.model.location.AddressLocation
import no.uio.ifi.in2000.team5.model.frostV0Response.*
import no.uio.ifi.in2000.team5.data.avarages.WeatherData
import no.uio.ifi.in2000.team5.data.frost.FrostRepo
import java.time.LocalDate

class TestTempFrostv0 {

    @Test
    fun testv0() {
        //ARRANGE
        val datasource = FrostDataSource()

        //ACT
        val url = datasource.buildMeanTempUrl("SN18810") //example station id

        //ASSERT
        //check that the url is correct with  v0
        assertTrue(url.startsWith("https://frost.met.no/observations/v0.jsonld?"))
    }

    @Test
    fun parseResponsev0() {
        //ARRANGE
        //this is a sample json response from the frost v0 api
        val sampleJson = """
            {
              "@context": "https://frost.met.no/schema",
              "@type": "ObservationResponse",
              "apiVersion": "v0",
              "license": "https://creativecommons.org/licenses/by/3.0/no/",
              "createdAt": "2025-05-04T11:14:02Z",
              "currentLink": "https://frost.met.no/observations/v0.jsonld?...",
              "data": [
                {
                  "sourceId": "SN18810:0",
                  "referenceTime": "2024-01-01T00:00:00.000Z",
                  "observations": [
                    {
                      "elementId": "mean(air_temperature P1D)",
                      "value": -4.2,
                      "unit": "degC",
                      "timeOffset": "PT0H",
                      "timeResolution": "P1D",
                      "qualityCode": 0
                    }
                  ]
                }
              ]
            }
            """

        //ACT
        //parse the json response
        val parsed = Json { ignoreUnknownKeys = true }
            .decodeFromString<V0ObservationResponse>(sampleJson)

        //ASSERT
        //the fields we care about
        //check that the parsed data is as expected
        assertEquals(1, parsed.data.size)
        assertEquals("SN18810:0", parsed.data[0].sourceId)

        val obs = parsed.data[0].observations.single()

        assertEquals("mean(air_temperature P1D)", obs.elementId)
        assertEquals(-4.2, obs.value, 0.001)

    }

    @Test
    fun callv0endpoint() = runBlocking {
        //ARRANGE
        var requestedUrl: String? = null
        var mockEngine = MockEngine { request ->
            requestedUrl = request.url.toString()
            //returns a valid v0-json, but empty to deserialize
            respond(
                content = """{"data": [], "@type": "ObservationResponse", "apiVersion": "v0"}""".trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf("Content-Type", "application/json")
            )
        }

        //set up http client with mock engine
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        //use a constructor to inject http client
        val datasource = FrostDataSource(client)

        //ACT
        val response: V0ObservationResponse? = datasource.getMeanTemp("SN18810")

        //ASSERT
        //check that the url is correct with v0
        //expect to get a non-null response
        assertNotNull(response)
        assertTrue(requestedUrl!!.startsWith("https://frost.met.no/observations/v0.jsonld?"))
        assertTrue(requestedUrl!!.contains("sources=SN18810"))

    }

    @Test
    fun findNearestTempStation() = runBlocking {
        //ARRANGE
        var requestedUrl: String? = null

        //a minimal sample response from the frost api
        val sampleStationsJson = """
          {
            "@context":"https://frost.met.no/schema",
            "@type":"LocationListResponse",
            "data":[
              {
                "id":"SN18810",
                "name":"Bergen-Voss",
                "geometry":{"type":"Point","coordinates":[5.33,60.39]},
                "elements":["mean(air_temperature P1D)","air_temperature","wind_speed"]
              }
            ]
          }
        """

        val mockEngine = MockEngine { request ->
            requestedUrl = request.url.toString()
            respond(
                content = sampleStationsJson,
                status = HttpStatusCode.OK,
                headers = headersOf("Content-Type", "application/json")
            )
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val datasource = FrostDataSource(client)

        //ACT
        val stationId = datasource.findNearestTempStationId(60.39, 5.33)

        //ASSERT
        assertEquals("SN18810", stationId)
    }

    @Test
    fun getMeanTempNearestStation() = runBlocking {
        //ARRANGE
        val geoJson = """
            [
              {
                "place_id": 0,
                "licence": "",
                "osm_type": "",
                "osm_id": 0,
                "boundingbox": ["",""],
                "lat": "60.0",
                "lon": "5.0",
                "display_name": "",
                "class": "",
                "type": "",
                "importance": 0.0
              }
            ]
            """.trimIndent()

        val geoClient = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    assertTrue(
                        request.url.toString().startsWith("https://geocode.maps.co")
                    )
                    respond(geoJson, headers = headersOf("Content-Type", "application/json"))
                }
            }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        val fakeGeo = GeoLocDataSource(geoClient)

        //a minimal sample response from the frost api for 2024-01-01
        val fakev0 = V0ObservationResponse(
            data = listOf(
                V0Series(
                    sourceId = "SNTEST",
                    referenceTime = "2024-01-01T00:00:00.000Z",
                    observations = listOf(
                        V0Observation(
                            elementId = "mean(air_temperature P1D)",
                            value = 12.3,
                            unit = "degC",
                            timeOffset = "PT0H",
                            timeResolution = "P1D",
                            qualityCode = 0
                        )
                    )
                )
            )
        )
        val v0StationAndObsEngine = MockEngine { request ->
            val url = request.url.toString()
            return@MockEngine when {
                url.contains("/locations/v0.jsonld") -> {
                    respond(
                        """{
                        "@type":"LocationListResponse",
                        "data":[
                            {
                                "id":"SN18810",
                                "elements":["mean(air_temperature P1D)"]
                            }
                        ]
                    }""",
                        headers = headersOf("Content-Type", "application/json")
                    )
                }

                url.contains("/observations/v0.jsonld") -> {
                    respond(
                        """
          {
            "@type":"ObservationResponse",
            "data":[
              {
                "sourceId":"SN18810:0",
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
                        headers = headersOf("Content-Type", "application/json")
                    )
                }

                else -> error("Uventet URL: $url")
            }
        }

        val frostClient = HttpClient(v0StationAndObsEngine) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        val fakeFrost = FrostDataSource(frostClient)

        val repo = FrostRepo(fakeFrost, fakeGeo)

        //ACT
        val result = repo.getMeanTemp("Oslo")

        //ASSERT
        assertNotNull(result)
        assertEquals(1, result!!.size)
        assertEquals(LocalDate.of(2024, 1, 1), result[0].date)
        assertEquals(12.3, result[0].value, 0.001)
    }
}

