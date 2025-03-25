package no.uio.ifi.in2000.team5.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(backAction: () -> Unit) {
    val expectedEnergy = 300
    val avgTemperature = 15
    val snowCoverage = 10
    val cloudCoverage = 40
    val production =220

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Solcelle Informasjon") },
                navigationIcon = {
                    IconButton(onClick = backAction) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Tilbake")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Top),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Forhold for solceller", style = MaterialTheme.typography.headlineLarge)

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Forventet energiproduksjon:", style = MaterialTheme.typography.headlineSmall)
                    Text("$expectedEnergy kWh", fontSize = 40.sp)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Gjennomsnittlig temperatur:", style = MaterialTheme.typography.headlineSmall)
                    Text("$avgTemperature °C", fontSize = 30.sp)
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Forventet inntak: ", style = MaterialTheme.typography.headlineSmall)
                    Text("$production ", fontSize = 30.sp)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Snødekke:", style = MaterialTheme.typography.headlineSmall)
                    Text("$snowCoverage %", fontSize = 30.sp)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Skydekke:", style = MaterialTheme.typography.headlineSmall)
                    Text("$cloudCoverage %", fontSize = 30.sp)
                }
            }
        }
    }
}

@Preview
@Composable
fun InfoPrev() {
    InfoScreen({})
}
