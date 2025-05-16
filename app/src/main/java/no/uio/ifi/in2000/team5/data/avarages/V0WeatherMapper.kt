package no.uio.ifi.in2000.team5.data.avarages

import android.util.Log
import no.uio.ifi.in2000.team5.model.frostV0Response.V0ObservationResponse
import java.time.LocalDate

// This function maps the V0ObservationResponse to a list of WeatherData objects.
fun mapV0ResponseToWeatherData(resp: V0ObservationResponse): List<WeatherData> {

    Log.d("LOG-A", "series‑count=${resp.data.size}")

    val out = resp.data.mapNotNull { series ->
        val date = LocalDate.parse(series.referenceTime.substring(0, 10))
        val obs = series.observations.firstOrNull() ?: return@mapNotNull null
        WeatherData(date = date, value = obs.value)
    }

    Log.d("LOG-B", "weatherData‑rows=${out.size}")
    Log.d("LOG-C", "first row = ${out.firstOrNull()}")
    return out
}