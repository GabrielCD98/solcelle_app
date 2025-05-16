package no.uio.ifi.in2000.team5.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team5.data.avarages.MonthlyData

@Composable

fun Table(
    temp: List<MonthlyData>?,
    cloud: List<MonthlyData>?,
    snow: List<MonthlyData>?
) {
    val months = monthMap().values.toList()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.5f),
            contentColor = Color.White
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Måned",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Temp (°C)",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Skydekke",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Snø (cm.)",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (temp != null && cloud != null && snow != null) {
                months.forEachIndexed { index, monthName ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(monthName, modifier = Modifier.weight(1f))
                        Text(
                            "${temp.getOrNull(index)?.sum?.toInt() ?: "-"}",
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${cloud.getOrNull(index)?.sum?.toInt() ?: "-"}",
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${snow.getOrNull(index)?.sum?.toInt() ?: "-"}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    CircularProgressIndicator(Modifier
                        .padding(16.dp)
                        .semantics {
                            contentDescription = "Laster gjennomsnittsdata"
                        })
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}