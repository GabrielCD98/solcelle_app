package no.uio.ifi.in2000.team5.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team5.ui.SavingsViewModel
import no.uio.ifi.in2000.team5.ui.theme.Team5_solcellerTheme
import no.uio.ifi.in2000.team5.ui.calculation.CalculationViewModel
import no.uio.ifi.in2000.team5.ui.calculation.LoadOption


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeProfileScreenContent(
    nextHourValue: String,
    restOfDayValue: String,
    tomorrowValue: String,
    dayAfterTomorrowValue: String,
    annualValue: String,
    roofOptions: List<String>,
    selectedRoof: String,
    onRoofSelected: (String) -> Unit,
    onMenuClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    monthlySaved: String,
    savedAnnually: String,
    loadDurations: List<Pair<LoadOption, Double>>
) {
    Scaffold(
        // Legg bottombaren her
        bottomBar = {
            Surface(
                tonalElevation = 4.dp,
                color = Color.White,
                modifier = Modifier
//                    .padding(bottom = 46.dp)
                    .fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = onHomeClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFC107),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Home,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Hjem")
                        }

                        Spacer(Modifier.width(16.dp))

                        Button(
                            onClick = onWeatherClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFC107),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Cloud,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Værdata")
                        }
                    }
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .offset(y = 300.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(
                            Modifier.height(30.dp)
                                .weight(1f)
                        )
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
                .padding(bottom = 56.dp)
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

            // Dropdown menu
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                TextField(
                    value = selectedRoof,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Velg takflate") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(
                        // beholde hvit bakgrunn
                        focusedContainerColor   = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor  = Color.White,
                        // gjøre alle indikatorer (underline) usynlige
                        focusedIndicatorColor   = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor  = Color.Transparent
                    ),
                    textStyle = TextStyle(color = Color.Black),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    roofOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onRoofSelected(option)
                                expanded = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            EnergyCard()
            Spacer(Modifier.height(24.dp))

            ProductionCard(
                nextHourProduction = nextHourValue,
                restOfDay = restOfDayValue,
                tomorrow = tomorrowValue,
                dayAfterTomorrow = dayAfterTomorrowValue,
                annual = annualValue,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(5.dp))

            // Kall EconomyCard med de nye parameterne
            EconomyCard(
                monthlySaved    = monthlySaved,
                savedAnnually   = savedAnnually,
                loadDurations  = loadDurations,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(80.dp))

            Spacer(modifier = Modifier.weight(1f))

            // Rad med to gule knapper
            Row(
                modifier = Modifier
                    .height(56.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
            }
            Spacer(Modifier.height(56.dp))
        }
    }
}

@Composable
fun HomeProfileScreen(
    profileName: String,
    profileCity: String,
    dataViewModel: CalculationViewModel,
    savingsViewModel: SavingsViewModel,
    onMenuClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onHomeClick: () -> Unit = {}
) {
    // Trigger kalkulasjon ved profilbytte
    LaunchedEffect(profileName) {
        dataViewModel.calculatePerRoof(profileName)
        dataViewModel.loadAnnualAverageForProfile(profileName)
    }

    // Dropdown + produksjons-tall...
    val summaries   = dataViewModel.roofSummaries.value
    val productions = dataViewModel.roofProductions.value
    val options = listOf("Alle") + summaries.map { "Tak ${it.roofId}" }
    var selected by remember { mutableStateOf("Alle") }

    val nextHour = when (selected) {
        "Alle" -> dataViewModel.nextHourProductionNY.value
        else   -> productions.find { "Tak ${it.roofId}" == selected }
            ?.hourly?.firstOrNull()?.productionW
    }
    val totalWhAll = productions.sumOf { it.totalWh }
    val restOfDay = when (selected) {
        "Alle" -> dataViewModel.productionRestOfDay.value
        else   -> productions.find { "Tak ${it.roofId}" == selected }
            ?.totalWh
            ?.let { roofWh -> dataViewModel.productionRestOfDay.value?.times(roofWh / totalWhAll) }
    }
    val tomorrow = when (selected) {
        "Alle" -> dataViewModel.productionTomorrow.value
        else   -> productions.find { "Tak ${it.roofId}" == selected }
            ?.totalWh?.let { roofWh -> dataViewModel.productionTomorrow.value?.times(roofWh / totalWhAll) }
    }
    val dayAfter = when (selected) {
        "Alle" -> dataViewModel.productionDayAfterTomorrow.value
        else   -> productions.find { "Tak ${it.roofId}" == selected }
            ?.totalWh?.let { roofWh -> dataViewModel.productionDayAfterTomorrow.value?.times(roofWh / totalWhAll) }
    }
    val annual = when (selected) {
        "Alle" -> dataViewModel.averageAnnualProduction.value
        else   -> dataViewModel.roofAnnualSummaries.value
            .find { "Tak ${it.roofId}" == selected }?.averageDailyWh
    }

    // Les driftstidene fra ViewModel
    val loadDurations by dataViewModel.loadDurations

    // Når annual er klart, kall computeSavings
    LaunchedEffect(annual) {
        annual?.let { dailyWh ->
            val annualKwh = dailyWh * 365 / 1000.0
            savingsViewModel.computeSavings(annualKwh)
        }
    }


    // Bygg sparingstekst
    val savingsState by savingsViewModel.uiState.collectAsState()
    val monthlySavedText = if (savingsState.isLoading) "Laster..."
    else "${"%.0f".format(savingsState.monthlySavings)} kr/mnd"
    val annualSavedText  = if (savingsState.isLoading) "Laster..."
    else "${"%.0f".format(savingsState.annualSavings)} kr/år"

    HomeProfileScreenContent(
        nextHourValue           = nextHour?.let { "%.2f Wh".format(it) } ?: "Henter data",
        restOfDayValue          = restOfDay?.let { "%.2f Wh".format(it) } ?: "Henter data",
        tomorrowValue           = tomorrow?.let { "%.2f Wh".format(it) } ?: "Henter data",
        dayAfterTomorrowValue   = dayAfter?.let { "%.2f Wh".format(it) } ?: "Henter data",
        annualValue             = annual?.let { "%.2f Wh".format(it) } ?: "Henter data",
        roofOptions             = options,
        selectedRoof            = selected,
        onRoofSelected          = { selected = it },
        onMenuClick             = onMenuClick,
        onSettingsClick         = onSettingsClick,
        onWeatherClick          = onWeatherClick,
        onHomeClick             = onHomeClick,
        monthlySaved   = monthlySavedText,
        savedAnnually  = annualSavedText,
        loadDurations  = loadDurations

    )
}

@Composable
private fun EnergyCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFFFFA000), modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text("Total energi produsert", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(8.dp))
            Text("2,450 kWh", style = MaterialTheme.typography.headlineMedium)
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
                Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(24.dp), tint = Color.Black)
                Spacer(Modifier.width(8.dp))
                Text("Expected production", style = MaterialTheme.typography.bodyMedium, color = Color.Black)
            }
            ProductionLine("Next hour", nextHourProduction)
            ProductionLine("Rest of day", restOfDay)
            ProductionLine("Tomorrow", tomorrow)
            ProductionLine("Day after tomorrow", dayAfterTomorrow)
            ProductionLine("Annual average (per day)", annual)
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
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f))
    ) {
        Column(
            modifier = Modifier.padding(25.dp),
            // Fjerner spacedBy her, så vi kan styre alt manuelt
        ) {
            // Økonomi‐seksjon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.AttachMoney,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Financial Overview",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
            }
            Spacer(Modifier.height(8.dp))
            ProductionLine("Money saved", monthlySaved)
            Spacer(Modifier.height(8.dp))
            ProductionLine("Annual support", savedAnnually)

            // Litt større mellomrom før neste seksjon
            Spacer(Modifier.height(45.dp))

            Text(
                "Hva du kan drifte med morgendagens strømproduksjon",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black
            )
            // Kort, justert mellomrom under denne overskriften:
            Spacer(Modifier.height(5.dp))

            // Her bruker vi en egen Column med mindre spacing:
            Column(
                verticalArrangement = Arrangement.spacedBy(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                loadDurations.forEach { (load, hours) ->
                    ProductionLine(
                        label = load.name,
                        value = "${"%.1f".format(hours)} t"
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductionLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
    }
}

@Preview(showBackground = true)
@Composable
fun HomeProfileScreenPreview() {
    val sampleLoads = listOf(
        LoadOption("LED-lys", 10)      to 2000.0,  // 2000 timer lys
        LoadOption("Kjøleskap", 100)   to 200.0,   // 200 timer kjøleskap
        LoadOption("Mobil­lading", 10)  to 2000.0,  // 2000 ladinger
        LoadOption("Laptop", 60)       to 333.0    // 333 timer PC
    )
    Team5_solcellerTheme {
        HomeProfileScreenContent(
            nextHourValue = "12.34 Wh",
            restOfDayValue = "8.50 Wh",
            tomorrowValue = "2344.00 Wh",
            dayAfterTomorrowValue = "800.00 Wh",
            annualValue = "3200.00 Wh",
            roofOptions = listOf("Alle", "Tak 1", "Tak 2"),
            selectedRoof = "Alle",
            onRoofSelected = {},
            onMenuClick = {},
            onSettingsClick = {},
            onWeatherClick = {},
            onHomeClick = {},
            monthlySaved = "4 900 kr/mnd",
            savedAnnually = "12 500 kr/år",
            loadDurations           = sampleLoads
        )
    }
}



