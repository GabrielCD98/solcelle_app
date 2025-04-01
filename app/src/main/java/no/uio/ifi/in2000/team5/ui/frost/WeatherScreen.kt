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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team5.data.avarages.MonthlyData
import no.uio.ifi.in2000.team5.model.FrostLocation.TSeries
import kotlin.math.roundToInt

val monthMap = mapOf(
    "01" to "Januar", "02" to "Februar", "03" to "Mars", "04" to "April", "05" to "Mai", "06" to "Juni",
    "07" to "Juli", "08" to "August", "09" to "September", "10" to "Oktober", "11" to "November", "12" to "Desember"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(loc: String, model: FrostViewModel, navController: NavController) {
    val uiState by model.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Informasjon for $loc") },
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
                            text = "Værvarsel",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }

                    items(uiState.data ?: emptyList()) { tSeries ->
                        WeatherCard(tSeries)
                    }
                }
            }
            Spacer(Modifier.padding(16.dp))
            Column {
                Text("Gjennomsnitt- og beregningsdata",
                    style = MaterialTheme.typography.headlineMedium
                )
                ExpandableCard(
                    title = "Gjennomsnittstemperatur",
                    description = "Gjennomsnittlig temperatur",
                    tableData = uiState.meanTemps
                )
                ExpandableCard(
                    title = "Skydekke",
                    description = "",
                    tableData = uiState.meanCloud
                )
                ExpandableCard(
                    title = "Snø",
                    description = "",
                    tableData = uiState.meanSnow
                )
                Row {
                    Box {
                        Text("Inkommende solenergi:",fontWeight=FontWeight.Bold)
                        //Hent beregning fra WM

                    }
                    Spacer(Modifier.padding(16.dp))
                    Box {
                        Text("Strømproduksjon:",fontWeight=FontWeight.Bold)
                        //Hent beregning fra WM

                    }
                }

            }
        }
    }
}

