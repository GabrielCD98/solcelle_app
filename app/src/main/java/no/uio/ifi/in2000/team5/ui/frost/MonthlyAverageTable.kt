package no.uio.ifi.in2000.team5.ui.frost

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team5.data.avarages.MonthlyData

//this file is used to display the monthly average table in the frost screen
@Composable
fun MonthlyAverageTable(tableData: List<MonthlyData>?) {
    val monthMap = mapOf(
        "01" to "Januar", "02" to "Februar", "03" to "Mars", "04" to "April", "05" to "Mai", "06" to "Juni",
        "07" to "Juli", "08" to "August", "09" to "September", "10" to "Oktober", "11" to "November", "12" to "Desember"
    )
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row {
            Text("Måned", fontWeight = FontWeight.Bold)
            Spacer(Modifier.padding(20.dp))
            Text("Snitt", fontWeight = FontWeight.Bold)
        }
        tableData?.forEach {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = monthMap[it.month] ?: it.month, fontSize = 16.sp)
                Text(text = " ${Math.round(it.sum)} ", fontSize = 16.sp)
            }
        }
    }
}

