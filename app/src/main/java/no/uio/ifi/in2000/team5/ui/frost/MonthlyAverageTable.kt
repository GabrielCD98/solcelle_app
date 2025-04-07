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
import no.uio.ifi.in2000.team5.model.monthMap

@Composable
fun MonthlyAverageTable(tableData: List<MonthlyData>?) {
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

