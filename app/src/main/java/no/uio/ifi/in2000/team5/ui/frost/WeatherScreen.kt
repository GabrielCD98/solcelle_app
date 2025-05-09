package no.uio.ifi.in2000.team5.ui.frost

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team5.utility.calculations.solarenergy.CalculationViewModel

val monthMap = mapOf(
    "01" to "Januar", "02" to "Februar", "03" to "Mars", "04" to "April", "05" to "Mai", "06" to "Juni",
    "07" to "Juli", "08" to "August", "09" to "September", "10" to "Oktober", "11" to "November", "12" to "Desember"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    loc: String,
    frostModel: FrostViewModel,
    dataViewModel: CalculationViewModel,
    navController: NavController
) {
    //Observe state variables
    val averageProduction = dataViewModel.averageDailyProduction.value


    val nextHourProductionNY = dataViewModel.nextHourProductionNY.value
    val productionRestOfDay = dataViewModel.productionRestOfDay.value
    val productionTomorrow = dataViewModel.productionTomorrow.value
    val productionDayAfterTomorrow = dataViewModel.productionDayAfterTomorrow.value
    val uiState by frostModel.uiState.collectAsState()
    //Get data into a local variable
    val weatherData = uiState.data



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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            //Weather Forecast Section
            Text(
                text = "Værvarsel",
                style = MaterialTheme.typography.headlineMedium
            )
            if (weatherData.isNullOrEmpty()) {
                Text("Ingen tilgjengelig data", fontSize = 18.sp)
            } else {
                weatherData.forEach { tSeries ->
                    WeatherCard(tSeries)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            //Average and calculation data section
            Text(
                "Gjennomsnitt- og beregningsdata",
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

            Spacer(modifier = Modifier.height(16.dp))

            //Examples of additional information boxes


            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "  Gjennomsnitt forventet strømproduksjon\n  (PVGIS) (Basert på årsdata fra 2020)",
                    fontWeight = FontWeight.Bold
                )
                averageProduction?.let {
                    Text("\n \n  %.2f Wh".format(it))
                } ?: Text("\n\n  Henter data")
            }

            Button(
                onClick = { navController.navigate("homeProfileScreen") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Til profil")
            }


            Box(modifier = Modifier.fillMaxWidth()) {
                Text("  produksjon neste time: ", fontWeight = FontWeight.Bold)
                nextHourProductionNY?.let {
                    Text("  \n  CFV: %.2f".format(it))
                } ?: Text("\n  Henter data")
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                Text("  Produksjon resten av dagen: ", fontWeight = FontWeight.Bold)
                productionRestOfDay?.let {
                    Text("  \n  CFV: %.2f".format(it))
                } ?: Text("\n  Henter data")
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Text("  Produksjon i morgen: ", fontWeight = FontWeight.Bold)
                productionTomorrow?.let {
                    Text("  \n  CFV: %.2f".format(it))
                } ?: Text("\n  Henter data")
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Text("  Produksjon i over i morgen: ", fontWeight = FontWeight.Bold)
                productionDayAfterTomorrow?.let {
                    Text("  \n  CFV: %.2f".format(it))
                } ?: Text("\n  Henter data")
            }

//            Spacer(modifier = Modifier.height(8.dp))
//            Box(modifier = Modifier.fillMaxWidth()) {
//                Text("  Temperatur test", fontWeight = FontWeight.Bold)
//                tempNextHour?.let {
//                    Text("\n  %.2f c".format(it))
//                } ?: Text("\n\n   Henter data")
//            }
        }
    }
}




