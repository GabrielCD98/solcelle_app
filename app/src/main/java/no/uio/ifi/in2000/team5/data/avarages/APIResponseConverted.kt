package no.uio.ifi.in2000.team5.data.avarages

import android.os.Build
import androidx.annotation.RequiresApi
import no.uio.ifi.in2000.team5.model.FrostLocation.AddressFrostResponse
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
fun mapFrostResponseToWeatherData(response: AddressFrostResponse): List<WeatherData> {
    return response.data.tseries.flatMap { series ->
        series.observations.orEmpty().mapNotNull { obs ->
            val value = obs.body.value.toDoubleOrNull()
            // Requires API level 26
            val date = LocalDate.parse(obs.time.substring(0, 10)) // Extract YYYY-MM-DD
            if (value != null && value != -32767.0) {
                WeatherData(date = date, value = value)
            } else null
        }
    }
}