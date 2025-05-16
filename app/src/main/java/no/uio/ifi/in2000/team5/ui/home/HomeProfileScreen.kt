package no.uio.ifi.in2000.team5.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team5.ui.savings.SavingsViewModel
import no.uio.ifi.in2000.team5.ui.calculation.CalculationViewModel
import no.uio.ifi.in2000.team5.ui.calculation.LoadOption
import no.uio.ifi.in2000.team5.ui.theme.Team5_solcellerTheme

//this file is used to display the home screen for the profile
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeProfileScreenContent(
    nextHourValue: String,
    restOfDayValue: String,
    tomorrowValue: String,
    dayAfterTomorrowValue: String,
    annualValue: String,
    annualValueYear: String,
    roofOptions: List<String>,
    selectedRoof: String,
    onRoofSelected: (String) -> Unit,
    // Area code
    areaOptions: List<String>,
    selectedArea: String,
    onAreaSelected: (String) -> Unit,
    onSettingsClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onNewSearchClick: () -> Unit = {},
    monthlySaved: String,
    savedAnnually: String,
    loadDurations: List<Pair<LoadOption, Double>>,

    ) {
    Scaffold(

        bottomBar = {
            Surface(
                tonalElevation = 4.dp,
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                Column {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Button(
                            onClick = onHomeClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFC107),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(
                                vertical = 8.dp,
                                horizontal = 12.dp
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = "Nytt søk",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Profiler",
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = onWeatherClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFC107),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(
                                vertical = 8.dp,
                                horizontal = 12.dp
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cloud,
                                    contentDescription = "Nytt søk",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Værdata",
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = onNewSearchClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFC107),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(
                                horizontal = 12.dp
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Nytt søk",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Nytt søk",
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        },

        containerColor = Color.White
    ) { innerPadding ->

        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Hjem",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Innstillinger",
                        tint = Color.White
                    )
                }
            }
            Spacer(Modifier.height(24.dp))

            // Dropdown for roof selection
            var roofExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = roofExpanded,
                onExpandedChange = { roofExpanded = !roofExpanded },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 9.dp)    // <— skyv hele boksen 16dp til høyre
            ) {
                TextField(
                    value = selectedRoof,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Velg takflate") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roofExpanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    textStyle = TextStyle(color = Color.Black),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = roofExpanded,
                    onDismissRequest = { roofExpanded = false }
                ) {
                    roofOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = { onRoofSelected(option); roofExpanded = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            EnergyCard(
                annualProduction = annualValueYear,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))

            ProductionCard(
                nextHourValue,
                restOfDayValue,
                tomorrowValue,
                dayAfterTomorrowValue,
                annualValue,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            // Dropdown for områdekode (plassert mellom Production og Economy)
            var areaExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = areaExpanded,
                onExpandedChange = { areaExpanded = !areaExpanded },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 9.dp)
            ) {
                TextField(
                    value = selectedArea,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Velg ditt område") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = areaExpanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    textStyle = TextStyle(color = Color.Black),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = areaExpanded,
                    onDismissRequest = { areaExpanded = false }
                ) {
                    areaOptions.forEach { label ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = { onAreaSelected(label); areaExpanded = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))

            EconomyCard(
                monthlySaved,
                savedAnnually,
                loadDurations,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(80.dp))

            Spacer(modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {}
        }
    }
}

@Composable
fun HomeProfileScreen(
    profileName: String,
    dataViewModel: CalculationViewModel,
    savingsViewModel: SavingsViewModel,
    onSettingsClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onNewSearchClick: () -> Unit = {},
) {
    LaunchedEffect(profileName) {
        dataViewModel.resetProductionData()
        dataViewModel.calculatePerRoof(profileName)
        dataViewModel.loadAnnualAverageForProfile(profileName)
    }

    val summaries = dataViewModel.roofSummaries.value
    val productions = dataViewModel.roofProductions.value
    val roofOptions = listOf("Alle") + summaries.map { "Tak ${it.roofId}" }
    var selectedRoof by remember { mutableStateOf("Alle") }


    val areaList = listOf(
        "Oslo / Øst-Norge" to "NO1",
        "Kristiansand / Sør-Norge" to "NO2",
        "Trondheim / Midt-Norge" to "NO3",
        "Tromsø / Nord-Norge" to "NO4",
        "Bergen / Vest-Norge" to "NO5"
    )
    val areaOptions = areaList.map { it.first }
    var selectedAreaLabel by remember { mutableStateOf(areaOptions.first()) }
    val selectedAreaCode = areaList.first { it.first == selectedAreaLabel }.second

    val nextHour = when (selectedRoof) {
        "Alle" -> dataViewModel.nextHourProductionNY.value
        else -> productions.find { "Tak ${it.roofId}" == selectedRoof }?.hourly?.firstOrNull()?.productionW
    }
    val totalWhAll = productions.sumOf { it.totalWh }
    val restOfDay = when (selectedRoof) {
        "Alle" -> dataViewModel.productionRestOfDay.value
        else -> productions.find { "Tak ${it.roofId}" == selectedRoof }?.totalWh?.let { roofWh ->
            dataViewModel.productionRestOfDay.value?.times(
                roofWh / totalWhAll
            )
        }
    }
    val tomorrow = when (selectedRoof) {
        "Alle" -> dataViewModel.productionTomorrow.value
        else -> productions.find { "Tak ${it.roofId}" == selectedRoof }?.totalWh?.let { roofWh ->
            dataViewModel.productionTomorrow.value?.times(
                roofWh / totalWhAll
            )
        }
    }
    val dayAfterTomorrow = when (selectedRoof) {
        "Alle" -> dataViewModel.productionDayAfterTomorrow.value
        else -> productions.find { "Tak ${it.roofId}" == selectedRoof }?.totalWh?.let { roofWh ->
            dataViewModel.productionDayAfterTomorrow.value?.times(
                roofWh / totalWhAll
            )
        }
    }
    val annualDailyWh = when (selectedRoof) {
        "Alle" -> dataViewModel.averageAnnualProduction.value
        else -> dataViewModel.roofAnnualSummaries.value.find { "Tak ${it.roofId}" == selectedRoof }?.averageDailyWh
    }

    val annualKwh = annualDailyWh
        ?.let { dailyWh -> dailyWh * 365 / 1000.0 }


    val loadDurations by dataViewModel.loadDurations


    LaunchedEffect(annualKwh, selectedAreaCode) {
        annualKwh?.let { savingsViewModel.computeSavings(selectedAreaCode, it) }
    }

    annualKwh
        ?.let { "%.2f kWh".format(it) }
        ?: "Henter data"


    val savingsState by savingsViewModel.uiState.collectAsState()
    val monthlySavedText =
        if (savingsState.isLoading) "Henter data" else "${"%.0f".format(savingsState.monthlySavings)} kr/mnd"
    val annualSavedText =
        if (savingsState.isLoading) "Henter data" else "${"%.0f".format(savingsState.annualSavings)} kr/år"



    HomeProfileScreenContent(
        nextHourValue = nextHour?.let { "%.2f kWh".format(it / 1000) } ?: "Henter data",
        restOfDayValue = restOfDay?.let { "%.2f kWh".format(it / 1000) } ?: "Henter data",
        tomorrowValue = tomorrow?.let { "%.2f kWh".format(it / 1000) } ?: "Henter data",
        dayAfterTomorrowValue = dayAfterTomorrow?.let { "%.2f Wh".format(it / 1000) }
            ?: "Henter data",
        annualValue = annualDailyWh?.let { "%.2f kWh".format(it / 1000) } ?: "Henter data",
        annualValueYear = annualDailyWh?.let { dailyWh -> "%.2f kWh".format(dailyWh * 365 / 1000.0) }
            ?: "Henter data",
        roofOptions = roofOptions,
        selectedRoof = selectedRoof,
        onRoofSelected = { selectedRoof = it },
        areaOptions = areaOptions,
        selectedArea = selectedAreaLabel,
        onAreaSelected = { selectedAreaLabel = it },
        onSettingsClick = onSettingsClick,
        onWeatherClick = onWeatherClick,
        onHomeClick = onHomeClick,
        onNewSearchClick = onNewSearchClick,
        monthlySaved = monthlySavedText,
        savedAnnually = annualSavedText,
        loadDurations = loadDurations
    )
}

@Composable
private fun EnergyCard(
    annualProduction: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Bolt,
                    contentDescription = null,
                    tint = Color(0xFFFFA000),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Estimert produksjon per år",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(8.dp))


            if (annualProduction == "Henter data") {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    annualProduction,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    }
}

@Composable
fun ProductionLineWithLoading(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    loadingToken: String = "Henter data"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        if (value == loadingToken) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
fun ProductionCard(
    nextHourProduction: String,
    restOfDay: String,
    tomorrow: String,
    dayAfterTomorrow: String,
    annual: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f))
    ) {
        Column(
            modifier = Modifier.padding(25.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = Color.Black
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Forventet produksjon",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
            }
            ProductionLineWithLoading("Neste time", nextHourProduction)
            ProductionLineWithLoading("Resten av dagen", restOfDay)
            ProductionLineWithLoading("I morgen", tomorrow)
            ProductionLineWithLoading("Overimorgen", dayAfterTomorrow)
            ProductionLineWithLoading("Årlig gjennomsnitt ( per dag )", annual)
        }
    }
}


@Composable
fun EconomyCard(
    monthlySaved: String,
    savedAnnually: String,
    loadDurations: List<Pair<LoadOption, Double>>,  // ← nytt!
    modifier: Modifier = Modifier

) {
    var showInfoDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f))
    ) {
        Column(
            modifier = Modifier.padding(25.dp),

            ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.AttachMoney,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Økonomisk oversikt",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
            }
            Spacer(Modifier.height(8.dp))
            ProductionLineWithLoading(
                "Månedlig sparing",
                monthlySaved,
                loadingToken = "Henter data"
            )
            Spacer(Modifier.height(8.dp))
            ProductionLineWithLoading("Årlig sparing", savedAnnually, loadingToken = "Henter data")
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 0.dp)
            ) {
                Text(
                    "Informasjon om strømstøtte",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
                Spacer(Modifier.width(1.dp))
                IconButton(onClick = { showInfoDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Mer info om strømstøtte",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "Hva du kan drifte med morgendagens strømproduksjon",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black
            )

            Spacer(Modifier.height(5.dp))


            Column(
                verticalArrangement = Arrangement.spacedBy(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                loadDurations.forEach { (load, hours) ->
                    ProductionLineWithLoading(
                        label = load.name,
                        value = "${"%.1f".format(hours)} t"
                    )
                }
            }
        }
    }
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("Informasjon om strømstøtte") },
            text = {
                Text(
                    """
                Regjeringen har innført en strømstøtteordning som:
                • Dekker 90 % av prisen på strøm over 
                  0,75 kr/kWh for inntil 
                  5 000 kWh per målepunkt per måned    
                  i perioden januar–desember 2025.

                • Fra 1. oktober 2025 planlegges en 
                  fastprisordning  
                  (“Norgespris”) på 0,40 kr/kWh.

                • Gjennom Enova kan du få inntil 
                  32 500 kr i støtte til solcelleanlegg:
                  – 7 500 kr i grunnstøtte  
                  – 1 250 kr per kW (opptil 20 kW)

                Med dagens strømpriser og støtteordninger ligger tilbakebetalingstiden  
                for et typisk solcelleanlegg på cirka 9–12 år, noe som gjør  solceller til en lønnsom langsiktig investering.
                """.trimIndent()
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}


@Preview(showBackground = true)
@Composable
fun HomeProfileScreenPreview() {
    val sampleLoads = listOf(
        LoadOption("LED-lys", 10) to 2000.0,
        LoadOption("Kjøleskap", 100) to 200.0,
        LoadOption("Mobil­lading", 10) to 2000.0,
        LoadOption("Laptop", 60) to 333.0
    )
    Team5_solcellerTheme {
        HomeProfileScreenContent(
            nextHourValue = "12.34 Wh",
            restOfDayValue = "8.50 Wh",
            tomorrowValue = "2344.00 Wh",
            dayAfterTomorrowValue = "800.00 Wh",
            annualValue = "3200.00 Wh",
            annualValueYear = "3 102.50 kWh",
            roofOptions = listOf("Alle", "Tak 1", "Tak 2"),
            selectedRoof = "Alle",
            onRoofSelected = {},
            // Områdekode for preview
            areaOptions = listOf("NO1", "NO2", "NO3", "NO4", "NO5"),
            selectedArea = "NO1",
            onAreaSelected = {},
            onSettingsClick = {},
            onWeatherClick = {},
            onHomeClick = {},
            monthlySaved = "4 900 kr/mnd",
            savedAnnually = "12 500 kr/år",
            loadDurations = sampleLoads
        )
    }
}



