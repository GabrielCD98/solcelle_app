package no.uio.ifi.in2000.team5

import org.junit.Test
import org.junit.Assert.*
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource

class TestTempFrostv0 {

    @Test
    fun testv0() {
        //ARRANGE
        val datasource = FrostDataSource()

        //ACT
        val url = datasource.buildMeanTempUrl("SN18810") //example station id

        //ASSERT
        assertTrue(url.startsWith("Url should use v0 endpoint","https://frost.met.no/observations/v0.jsonld?"))
    }
}