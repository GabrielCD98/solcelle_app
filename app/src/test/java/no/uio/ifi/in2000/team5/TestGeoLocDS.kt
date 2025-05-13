package no.uio.ifi.in2000.team5

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

//unit tests for GeoLocDataSource
class TestGeoLocDS {
    //builds a GeoLocDataSource with a mock engine that always returns the given json
    private fun ds(json: String, status: HttpStatusCode = HttpStatusCode.OK): GeoLocDataSource {
        val engine = MockEngine { //intercept all requests
            respond(
                content = json,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        return GeoLocDataSource(HttpClient(engine) { install(ContentNegotiation) { json() } })
    }

    @Test
    //tests that the first element in the list is returned
    fun addressReturnsFirstElement() = runBlocking {
        //Arrange
        //Mock JSON response
        val fakeJson = """
            [{
              "place_id": 123,
              "licence": "test",
              "osm_type": "way",
              "osm_id": 456,
              "boundingbox": ["59.90","59.92","10.74","10.76"],
              "lat": "59.91",
              "lon": "10.75",
              "display_name": "Oslo, Norway",
              "class": "place",
              "type": "city",
              "importance": 0.9
            }]
        """.trimIndent()
        val geoloc = ds(fakeJson)

        //Act
        val result = geoloc.fetchByAddress("Oslo")

        //Assert
        assertNotNull(result)
        assertEquals("59.91", result?.lat)
        assertEquals("10.75", result?.lon)
    }

    @Test
    //tests that null is returned when the list is empty
    fun addressReturnsNull() = runBlocking {
        // Arrange – empty array
        val geoloc = ds("[]")

        //Act
        val result = geoloc.fetchByAddress("Nowhere")

        //Assert
        assertNull(result)
    }

    @Test
    //tests that null is returned when the request fails
    fun addressNullOnHttpError() = runBlocking {
        //Arrange
        //server error 500 but body is still valid json
        val geoloc = ds("[]", status = HttpStatusCode.InternalServerError)

        //Act
        val result = geoloc.fetchByAddress("Errorville")

        //Assert
        assertNull(result)
    }
}