package no.uio.ifi.in2000.team5

import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource
import no.uio.ifi.in2000.team5.model.frostLocation.AddressFrostResponse
import no.uio.ifi.in2000.team5.model.location.AddressLocation
import org.junit.Assert.assertTrue
import org.junit.Test

class TestGeoAPI {
    @Test
    fun testGeo() {
        val source = GeoLocDataSource()
        val src2 = FrostDataSource()
        runBlocking {
            val locData: AddressLocation? = source.fetchByAddress("tjuvåsen+5")
            if (locData != null) {
                val result: AddressFrostResponse? = src2.fetchByCoords(locData.lat, locData.lon)
                println(result)
                assertTrue(result != null)
            }
        }

    }

}