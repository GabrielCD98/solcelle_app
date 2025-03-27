package no.uio.ifi.in2000.team5.data.avarages

import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import no.uio.ifi.in2000.team5.data.frost.FrostDataSource
import no.uio.ifi.in2000.team5.model.FrostLocation.AddressFrostResponse
// TODO: Tror koden er helt unødvendig nå. Slett senere.
//class WeatherAggregatorRepository(
//    private val frostDataSource: FrostDataSource,
//    private val weatherRepo: WeatherRepo
//) {
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    suspend fun getAggregatedWeatherData(location: String): AggregatedWeatherData? = coroutineScope {
//        // Launch API calls concurrently to improve performance
//        val airTempDeferred = async { frostDataSource.getMeanAirTemp(location) }
//        val cloudDeferred = async { frostDataSource.getMeanCloudArea(location) }
//        val snowDeferred = async { frostDataSource.getSnowThickness(location) }
//
//        // Await the results of the API calls
//        val airTempResponse = airTempDeferred.await()
//        val cloudResponse = cloudDeferred.await()
//        val snowResponse = snowDeferred.await()
//
//        // If any of the responses are null, return null (fail gracefully)
//        if (airTempResponse == null || cloudResponse == null || snowResponse == null) {
//            return@coroutineScope null
//        }
//
//        // Convert the API responses to lists of WeatherData (date + value)
//        val airTempData = mapFrostResponseToWeatherData(airTempResponse)
//        val cloudData = mapFrostResponseToWeatherData(cloudResponse)
//        val snowData = mapFrostResponseToWeatherData(snowResponse)
//
//        // Use WeatherRepo to group and average data by month
//        val temperatureAverages = weatherRepo.getMonthlyData(airTempData)
//        val cloudAverages = weatherRepo.getMonthlyData(cloudData)
//        val snowAverages = weatherRepo.getMonthlyData(snowData)
//
//        // Package the results into one aggregated object
//        AggregatedWeatherData(
//            temperatureAverages = temperatureAverages,
//            cloudAverages = cloudAverages,
//            snowAverages = snowAverages
//        )
//    }
//}
