package no.uio.ifi.in2000.team5.ui.frost

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(loc: String, model: FrostViewModel,navController: NavController) {
    val uiState by model.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Værvarsel for $loc") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("HomeScreen") }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.loading -> CircularProgressIndicator()

                uiState.data.isNullOrEmpty() -> Text("Ingen tilgjengelig data", fontSize = 18.sp)

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Værdata",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }

                    items(uiState.data ?: emptyList()) { tSeries ->
                        WeatherCard(tSeries)
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherCard(tSeries: no.uio.ifi.in2000.team5.model.FrostLocation.TSeries) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Stasjon: ${tSeries.header.extra.station.shortname}", fontSize = 18.sp)
            Text(text = "Verdi: ${tSeries.header.extra.element.name} (${tSeries.header.extra.element.unit})")


            Text("Observasjoner",fontWeight = FontWeight.Bold)
            tSeries.observations?.forEach { it ->
                Text("Observasjonstid: ${it.time}")
                Text(" ${it.body.value }",
                    fontSize =40.sp,style = MaterialTheme.typography.headlineLarge)

            }
    }
    }
}
