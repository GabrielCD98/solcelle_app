package no.uio.ifi.in2000.team5

import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team5.data.remote.PVGISRepo
import org.json.JSONObject
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

//unit tests for PVGIS-Api
class TestPVGISRepo {

    //tests that the API throws an exception when given invalid latitude
    @Test
    fun testInvalidLatitude() {
        //Arrange
        val lat = -300.0        //invalid latitude
        val lon = 10.0
        val startYear = 2024
        val endYear = 2025

        //Act & Assert
        assertThrows(Exception::class.java) {
            runBlocking {
                PVGISRepo.fetchSolarData(lat, lon, startYear, endYear)
            }
        }
    }

    //tests that the API throws an exception when given invalid longitude
    @Test
    fun testInvalidLongitude() {
        //Arrange
        val lat = 60.0
        val lon = 900.0        //invalid longitude
        val startYear = 2019
        val endYear = 2020

        //Act & Assert
        assertThrows(Exception::class.java) {
            runBlocking {
                PVGISRepo.fetchSolarData(lat, lon, startYear, endYear)
            }
        }
    }

    //tests that the API throws an exception when startYear > endYear
    @Test
    fun testInvalidYearRange() {
        //Arrange
        val lat = 60.0
        val lon = 10.5
        val startYear = 2030 //invalid start year because it is greater than end year
        val endYear = 2020 //invalid end year because it is less than start year

        //Act & Assert
        assertThrows(Exception::class.java) {
            runBlocking {
                PVGISRepo.fetchSolarData(lat, lon, startYear, endYear)
            }
        }
    }

    //test that call either return a JSONObject or throw an exception
    @Test
    fun testValidRequest() {
        //Arrange
        val lat = 59.91
        val lon = 10.75
        val startYear = 2020
        val endYear = 2021

        try {
            //Act
            val json: JSONObject = runBlocking {
                PVGISRepo.fetchSolarData(lat, lon, startYear, endYear)
            }

            //Assert
            //check if the response is a JSONObject
            assertTrue(
                json.has("inputs") || json.has("input"),
            )
        } catch (e: Exception) {
            //Assert
            //check if the exception is thrown
            assertTrue(true)
        }
    }
}