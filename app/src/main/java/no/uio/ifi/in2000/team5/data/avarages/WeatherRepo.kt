package no.uio.ifi.in2000.team5.data.avarages

import android.os.Build
import androidx.annotation.RequiresApi
import no.uio.ifi.in2000.team5.model.FrostLocation.AddressFrostResponse
import java.time.ZonedDateTime

import java.time.Month

import java.time.LocalDate


// Data model representing a weather record
data class WeatherData(
    val date: LocalDate,
    val value: Double
)

// Data model for aggregating monthly data.
// The month is stored as a formatted two-digit string ("01", "02", ..., "12").
data class MonthlyData(
    val month: String,  // formatted "01", "02", ..., "12"
    var sum: Double = 0.0,
    var count: Int = 0
)

// Repository class responsible for processing weather data.
class WeatherRepo {

    /**
     * Aggregates weather data by month. For each month (formatted as "01", "02", ... "12"),
     * it sums up the value field and counts the number of entries.
     *
     * @param weatherData a list of WeatherData records.
     * @return a sorted list of MonthlyData objects.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun getMonthlyData(weatherData: List<WeatherData>): List<MonthlyData> {
        val monthlyDataMap = mutableMapOf<String, MonthlyData>()

        weatherData.forEach { data ->
            // Extract the month from the date as an integer (1–12) and convert it to a two-digit string.
            // API level 26 needed here for .monthValue.
            val monthKey = data.date.monthValue.toString().padStart(2, '0')

            // Retrieve or create a MonthlyData object for this month.
            val monthlyData = monthlyDataMap.getOrPut(monthKey) { MonthlyData(month = monthKey) }

            // Accumulate the value.
            monthlyData.sum += data.value
            monthlyData.count++
        }

        // Return the monthly data sorted by month.
        return monthlyDataMap.values.sortedBy { it.month }
    }
}


//class WeatherRepo(){
//
//    val frostResponse: AddressFrostResponse? = getMeanCloudArea(location)
//
//    private fun getMeanCloudArea(location: String): AddressFrostResponse? {
//    }
//    frostResponse?.let { response ->
//        val observations = mapFrostResponseToObservations(response)
//        val monthlyAverages = calculateAverage(observations)
//        // Now expose monthlyAverages to your ViewModel/UI.
//    }
//
//    // Data class used to accumulate values.
//    data class MonthlyCloudData(
//        val month: String,  // formatted "01", "02", ..., "12"
//        var sum: Double = 0.0,
//        var count: Int = 0
//    )
//
//    // Data class for the final result.
//    data class MonthlyCloudAverage(
//        val month: String,
//        val average: Double,
//        val count: Int
//    )
//
//    // Assume these classes represent your API observation structure.
//    data class Observation(
//        val time: String,              // e.g., "2024-01-01T23:00:00Z"
//        val body: ObservationBody
//    )
//
//    data class ObservationBody(
//        val qualitycode: String,       // Only add value if qualitycode == "0" or "1"
//        val value: String              // Needs to be converted to Double
//    )
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    fun calculateAverage(observations: List<Observation>): List<MonthlyCloudAverage> {
//        // Initialize list with 12 entries for months "01" to "12"
//        val monthlyData = (1..12).map { month ->
//            MonthlyCloudData(month = String.format("%02d", month))
//        }.toMutableList()
//
//        // Iterate over each observation.
//        observations.forEach { obs ->
//            // Only process if qualitycode is "0" or "1".
//            if (obs.body.qualitycode == "0" || obs.body.qualitycode == "1") {
//                // Try converting the value to a Double.
//                val value = obs.body.value.toDoubleOrNull() ?: return@forEach
//
//                // Parse the observation time (assumed to be in ISO-8601 format) to get the month.
//                val monthNumber = ZonedDateTime.parse(obs.time).monthValue  // Returns 1..12
//                // Use the month number (minus one for zero-based index) to update the appropriate entry.
//                val index = monthNumber - 1
//                monthlyData[index].apply {
//                    sum += value
//                    count++
//                }
//            }
//        }
//
//        // Create the final list: for each month, calculate the average.
//        return monthlyData.map { data ->
//            val avg = if (data.count > 0) data.sum / data.count else 0.0
//            MonthlyCloudAverage(data.month, avg, data.count)
//        }
//    }
//}