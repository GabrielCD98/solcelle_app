package no.uio.ifi.in2000.team5.data.avarages

import android.os.Build
import androidx.annotation.RequiresApi
import no.uio.ifi.in2000.team5.model.FrostLocation.AddressFrostResponse
import java.time.LocalDate




@RequiresApi(Build.VERSION_CODES.O)
fun mapFrostResponseToWeatherData(response: AddressFrostResponse, type: String): List<WeatherData> {
    // Map to hold month (as integer 1-12) -> list of processed observation values
    val monthlyValues = mutableMapOf<Int, MutableList<Double>>()

    // Iterate over each TSeries and its observations
    response.data.tseries.forEach { series ->
        series.observations.orEmpty().forEach { obs ->
            val rawValue = obs.body.value.toDoubleOrNull()
            if (rawValue != null && rawValue != -32767.0) {
                // Process the value according to the type.
                val processedValue: Double? = when (type) {
                    "cloud" -> {
                        // If value is -3 or 9, skip it (return null)
                        if (rawValue == -3.0 || rawValue == 9.0) null else rawValue
                    }
                    "snow" -> {
                        // Convert -1 value to 0 (for snow, -1 means no snow)
                        if (rawValue == -1.0) 0.0 else rawValue
                    }
                    else -> rawValue // For "temp" or any other types, leave the value unchanged.
                }
                if (processedValue != null) {
                    // Parse the date from the observation (format "YYYY-MM-DD")
                    val date = LocalDate.parse(obs.time.substring(0, 10))
                    // Group processed values by month
                    monthlyValues.getOrPut(date.monthValue) { mutableListOf() }.add(processedValue)
                }
            }
        }
    }

    // Assume all observations are from the same year; otherwise, adjust this logic.
    val year = response.data.tseries.firstOrNull()?.observations?.firstOrNull()?.let {
        LocalDate.parse(it.time.substring(0, 10)).year
    } ?: LocalDate.now().year

    // Produce a WeatherData entry for each month (1 to 12) with the computed average value.
    return (1..12).map { month ->
        val values = monthlyValues[month]
        val avg = if (!values.isNullOrEmpty()) values.average() else 0.0
        // Use the first day of the month as a representative date.
        WeatherData(date = LocalDate.of(year, month, 1), value = avg)
    }
}



