package no.uio.ifi.in2000.team5

//import no.uio.ifi.in2000.team5.data.location.GeoLocDataSource

import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team5.data.avarages.WeatherData
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource
import no.uio.ifi.in2000.team5.data.frost.FrostRepo
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@Ignore("Network‐based smoke tests — ignored in unit suite")
class TestAPICall {
    @Test
    fun api_test() {
        val repo = FrostRepo(FrostDataSource())
        runBlocking {
            val results: List<WeatherData>? = repo.getMeanTemp("oslo")
            results?.forEach { result -> println(result) }
            assertTrue(results != null)
        }
    }

    @Test
    fun api_cloud_test() {
        val repo = FrostRepo(FrostDataSource())
        runBlocking {
            val results: List<WeatherData>? = repo.getMeanCloud("oslo")
            results?.forEach { result -> println(result) }
            assertTrue(results != null)
        }
    }

    @Test
    fun api_snow_test() {
        val repo = FrostRepo(FrostDataSource())
        runBlocking {
            val results: List<WeatherData>? = repo.getMeanSnow("oslo")
            results?.forEach { result -> println(result) }
            assertTrue(results != null)
        }
    }


}













