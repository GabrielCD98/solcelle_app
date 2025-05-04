package no.uio.ifi.in2000.team5

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Test
import org.junit.Assert.*
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource
import no.uio.ifi.in2000.team5.model.frostV0Response.V0ObservationResponse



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
            .decodeFromString<V0ObservationResponse> (sampleJson)

        //ASSERT
        //the fields we care about
        //check that the parsed data is as expected
        assertEquals(1, parsed.data.size)
        assertEquals("SN18810:0", parsed.data[0].sourceId)

        val obs = parsed.data[0].observations.single()

        assertEquals("mean(air_temperature P1D)", obs.elementId)
        assertEquals(-4.2, obs.value, 0.001)

    }
}
