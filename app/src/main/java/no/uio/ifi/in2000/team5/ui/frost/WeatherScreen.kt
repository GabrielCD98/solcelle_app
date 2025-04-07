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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import no.uio.ifi.in2000.team5.utility.calculations.solarenergy.DataViewModel
import no.uio.ifi.in2000.team5.data.avarages.MonthlyData
import no.uio.ifi.in2000.team5.model.FrostLocation.TSeries

import kotlin.math.roundToInt
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    loc: String,
    frostModel: FrostViewModel,
    dataViewModel: DataViewModel,
    navController: NavController
) {

    val uiState by frostModel.uiState.collectAsState()
    // Hent data til en lokal variabel
    val weatherData = uiState.data

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Informasjon for ${uiState.location}") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("HomeScreen") }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Værvarsel-delen
            Text(
                text = "Værvarsel",
                style = MaterialTheme.typography.headlineMedium
            )
            if (weatherData.isNullOrEmpty()) {
                CircularProgressIndicator()

            } else {
                weatherData.forEach { tSeries ->
                    WeatherCard(tSeries)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gjennomsnitt- og beregningsdata-delen
            Text(
                "Gjennomsnitt- og beregningsdata",
                style = MaterialTheme.typography.headlineMedium
            )
            ExpandableCard(
                title = "månedlig Gjennomsnittstemperatur",
                description = "Gjennomsnittlig temperatur",
                tableData = uiState.meanTemps
            )
            ExpandableCard(
                title = "Skydekke per måned",
                description = "",
                tableData = uiState.meanCloud
            )
            ExpandableCard(
                title = "Snø per måned",
                description = "",
                tableData = uiState.meanSnow
            )

            Spacer(modifier = Modifier.height(16.dp))

           Column {
               CalCard(dataViewModel)
           }

        }
    }
}




