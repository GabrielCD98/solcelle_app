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
            Column {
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
            }
        }
    }
}

@Composable
fun WeatherCard(tSeries: TSeries) {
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
            tSeries.observations?.firstOrNull()?.let {
                val temp = it.body.value.toDouble().roundToInt()
                Text(

                    "${temp}°C",
                    fontSize = 40.sp, style = MaterialTheme.typography.headlineLarge
                )
            }
        }
    }
}

@Composable
fun ExpandableCard(
    title: String,
    description: String,
    tableData: List<MonthlyData>?
) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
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
            if (expanded) {
                Text(text = description)
                Spacer(modifier = Modifier.height(8.dp))
                MonthlyAverageTable(tableData)
            }
        }
    }
}

@Composable
fun MonthlyAverageTable(tableData: List<MonthlyData>?) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        if (tableData != null) {
            tableData.forEach {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = monthMap[it.month] ?: it.month, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = "Snitt: ${it.sum}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}
