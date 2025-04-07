package no.uio.ifi.in2000.team5.ui.frost

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team5.utility.calculations.solarenergy.DataViewModel

@Composable
fun CalCard(model: DataViewModel) {
    val averageProduction = model.averageDailyProduction.value
    val iClear = model.iClearValue.value
    val incomingSolarEnergy = model.incomingSolarEnergy.value
    val cloudFractionValue = model.cloudFractionValue.value
    val nextHourProduction = model.nextHourProduction.value
    val tempNextHour = model.tempNextHour.value

    Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        ExpandableStatCard(
            title = "Skyer (neste time)",
            content = {
                cloudFractionValue?.let {
                    Text("CFV: %.2f".format(it))
                } ?: Text("Henter data")
            }
        )
        ExpandableStatCard(
            title = "Forventet strømproduksjon ",
            content = {
                nextHourProduction?.let {
                    Text("%.2f Wh".format(it))
                } ?: Text("Henter data")
            }
        )
        ExpandableStatCard(
            title = "forventet strømproduksjon\n(PVGIS, 2020)",
            content = {
                averageProduction?.let {
                    Text("%.2f Wh".format(it))
                } ?: Text("Henter data")
            }
        )
        ExpandableStatCard(
            title = "Temperatur neste time",
            content = {
                tempNextHour?.let {
                    Text("%.2f °C".format(it))
                } ?: Text("Henter data")
            }
        )
        ExpandableStatCard(
            title = "Forv. inkommende solenergi",
            content = {
                incomingSolarEnergy?.let {
                    Text("G(i): %.2f W/m²".format(it))
                } ?: Text("Henter data")
            }
        )
    }
}

@Composable
fun ExpandableStatCard(
    title: String,
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ArrowBack else Icons.Default.ArrowBack,
                        contentDescription = if (expanded) "Skjul" else "Vis mer"
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    content()
                }
            }
        }
    }
}
