package no.uio.ifi.in2000.team5.data.avarages

import android.os.Build
import androidx.annotation.RequiresApi
import no.uio.ifi.in2000.team5.model.frostV0Response.V0ObservationResponse
import java.time.LocalDate

//converts a V0 observation response (daily mean temp) to our common WeatherData model.
@RequiresApi(Build.VERSION_CODES.O)
fun mapV0ResponseToWeatherData(res: V0ObservationResponse): List<WeatherData> {
    return res.data.flatMap { series ->
        series.observations.orEmpty().mapNotNull { obs ->
            //only quality code 0
            if (obs.qualityCode == 0) {
                //referance time "YYYY-MM-DDTHH:MM:SS.ZZZZ"
                val date = LocalDate.parse(series.referenceTime.substring(0, 10))
                WeatherData(date, obs.value)
            } else null
        }
    }
}