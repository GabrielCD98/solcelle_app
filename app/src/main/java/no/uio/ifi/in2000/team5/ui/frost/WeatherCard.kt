package no.uio.ifi.in2000.team5.ui.frost

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team5.model.frostLocation.TSeries
import kotlin.math.roundToInt

//this file is used to display the weather card in the frost screen
@Composable
fun WeatherCard(tSeries: TSeries) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.6f),
            contentColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Stasjon: ${tSeries.header.extra.station.shortname}", fontSize = 18.sp)
            tSeries.observations?.firstOrNull()?.let {
                val temp = it.body.value.toDouble().roundToInt()
                Text(
                    "${temp}°C",
                    fontSize = 40.sp, style = MaterialTheme.typography.headlineLarge
                )
            }
        }
    }
}
