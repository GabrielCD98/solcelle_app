package no.uio.ifi.in2000.team5

import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource
import no.uio.ifi.in2000.team5.data.frost.FrostRepo
import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource
import no.uio.ifi.in2000.team5.model.location.*
//import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource

import no.uio.ifi.in2000.team5.model.TSeries


import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class TestAPICall {
    @Test
    fun api_test() {
        val repo = FrostRepo(FrostDataSource())
        runBlocking {
            //val x =repo.getSampleData()
            val liste: List<TSeries>? = repo.getExampleData("tvedestrand")
            liste?.forEach { println(it.header.extra) }
            assertTrue(liste != null)

        }
    }


}
















