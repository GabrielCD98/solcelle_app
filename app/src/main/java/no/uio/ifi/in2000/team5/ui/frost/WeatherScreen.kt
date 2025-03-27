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
import no.uio.ifi.in2000.team5.data.avarages.MonthlyData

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

    Column(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ExpandableCard(
            title = "Gj.snitt temperatur",
            description = "",
            tableData = getMonthlyAverageTable("air_temperature")
        )

        ExpandableCard(
            title = "Gj.snitt snø",
            description = "",
            tableData = getMonthlyAverageTable("surface_snow_thickness")
        )

        ExpandableCard(
            title = "Skydekke",
            description = "",
            tableData = getMonthlyAverageTable("cloud_area_fraction")

        )
    }

}

fun getMonthlyAverageTable(element: String): List<Pair<String, String>> {
    return listOf(
        "jan" to "N/A",
        "feb" to "N/A",
        "mar" to "N/A",
        "apr" to "N/A",
        "mai" to "N/A",
        "juni" to "N/A",
        "juli" to "N/A",
        "aug" to "N/A",
        "sept" to "N/A",
        "okt" to "N/A",
        "nov" to "N/A",
        "des" to "N/A"
    )
}

@Composable
fun ExpandableCard(
    title: String,
    description: String,
    tableData: List<Pair<String, String>>
){
    var expanded by remember { mutableStateOf(false) }
    Card (modifier = Modifier.
    fillMaxWidth()
    .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ){
        Column (modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
        ) {
            Row (verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    modifier = Modifier.weight(6f),
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    modifier = Modifier.weight(1f),
                    onClick = { expanded = !expanded }
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ArrowBack else Icons.Default.ArrowBack,
                        contentDescription = if (expanded) "Vis mindre" else "Vis mer"
                    )
                }
            }
            if(expanded) {
                Text(
                    text = description,
                )
                Spacer(modifier = Modifier.height(8.dp))
                MonthlyAverageTable(tableData)
            }
        }
    }
}

@Composable
fun MonthlyAverageTable(tableData: List<Pair<String, String>>) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        tableData.forEach { (month, value) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = month, fontWeight = FontWeight.Bold)
                Text(text = value)
            }
        }
    }
}




