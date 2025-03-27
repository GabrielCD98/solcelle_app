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
    val month: String,   // formatted "01", "02", ..., "12"
    var sum: Double, // average value for the month
    var count: Int = 0   // number of entries (if needed)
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
            val monthKey = data.date.monthValue.toString().padStart(2, '0')
            val monthlyData = monthlyDataMap.getOrPut(monthKey) { MonthlyData(month = monthKey, sum = 0.0, count = 0) }
            monthlyData.sum += data.value
            monthlyData.count++
        }

        // Compute the average for each month and ensure 12 months are represented.
        return (1..12).map { month ->
            val key = month.toString().padStart(2, '0')
            val dataForMonth = monthlyDataMap[key]
            if (dataForMonth != null && dataForMonth.count > 0) {
                // Here, "sum" is overwritten with the average value.
                MonthlyData(month = key, sum = dataForMonth.sum / dataForMonth.count, count = dataForMonth.count)
            } else {
                MonthlyData(month = key, sum = 0.0, count = 0)
            }
        }
    }
}


