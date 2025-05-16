package no.uio.ifi.in2000.team5

import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team5.data.remote.LocationForecastApi
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

//unit tests for LocationForecastApi
class TestLocationForecastApi {
    //tests that the API throws an exception when given invalid latitude
    @Test
    fun invalidLat() {
        //latitude below -90 should throw an exception
        //Arrange
        val lat = -100.0 //invalid latitude
        val lon = 10.0

        //Act & Assert
        assertThrows(Exception::class.java) {
            runBlocking {
                LocationForecastApi.fetchHourlyForecast(lat, lon)
            }
        }
    }

    //tests that the API throws an exception when given invalid longitude
    @Test
    fun invalidLon() {
        //longitude above 180 should throw an exception
        //Arrange
        val lat = 60.0
        val lon = 900.0 //invalid longitude

        //Act& Assert
        assertThrows(Exception::class.java) {
            runBlocking {
                LocationForecastApi.fetchHourlyForecast(lat, lon)
            }
        }
    }

    //tests that the API returns data for a valid location or throws an exception
    @Test
    fun fetchReturnsDataOrThrows() {
        //Arrange
        val lat = 59.91   // Oslo
        val lon = 10.75

        try {
            //Act
            val list = runBlocking {
                LocationForecastApi.fetchHourlyForecast(lat, lon)
            }
            //Assert
            assertTrue(list.isNotEmpty())
        } catch (e: Exception) {
            //Assert
            assertTrue(true)
        }
    }

    //tests that the API throws an exception when given 0,0
    @Test
    fun zeroThrows() {

        //Arrange
        val lat = 0.0
        val lon = 0.0

        //Act & Assert
        assertThrows(Exception::class.java) {
            runBlocking {
                LocationForecastApi.fetchHourlyForecast(lat, lon)
            }
        }
    }
}
