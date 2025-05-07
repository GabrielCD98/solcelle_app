import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import no.uio.ifi.in2000.team5.model.LocationForecastResponse.HourlyProduction
import no.uio.ifi.in2000.team5.ui.theme.Team5_solcellerTheme
import no.uio.ifi.in2000.team5.utility.calculations.solarenergy.CalculationViewModel

// 1) Ren UI – Content Composable med kun to dynamiske felt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeProfileScreenContent(
    nextHourValue: Double?,
    annualValue: Double?,
    restOfDayValue: Double?,           // ← ny!
    tomorrowValue: Double?,
    datAfterTomorrowValue: Double?,
    onMenuClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onHomeClick: () -> Unit = {}
) {
    // Formater feltene eller vis "Henter data"
    val nextHourText = nextHourValue?.let { "%.2f Wh".format(it) } ?: "Henter data"
    val annualText   = annualValue?.let   { "%.2f Wh".format(it) } ?: "Henter data"
    val restOfDayText = restOfDayValue?.let   { "%.2f Wh".format(it) } ?: "Henter data"
    val tomorrowText = tomorrowValue?.let   { "%.2f Wh".format(it) } ?: "Henter data"
    val afterTomorrowText = datAfterTomorrowValue?.let   { "%.2f Wh".format(it) } ?: "Henter data"

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Hjem - strøm") },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Meny")
                    }
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Innstillinger")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = onHomeClick,
                    icon = { Icon(Icons.Default.Home, contentDescription = "Hjem") },
                    label = { Text("Hjem") },
                    alwaysShowLabel = false
                )
            }
        },
        containerColor = Color(0xFF2196F3)
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Tittelrad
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
                    Icon(Icons.Default.Settings, contentDescription = "Innstillinger", tint = Color.White)
                }
            }
            Spacer(Modifier.height(24.dp))

            // Total energi-kort
            EnergyCard()
            Spacer(Modifier.height(24.dp))

            // Forventet produksjon med to dynamiske verdier
            ProductionCard(
                nextHourProduction  = nextHourText,
                restOfDay           = restOfDayText,
                tomorrow            = tomorrowText,
                dayAfterTomorrow = afterTomorrowText,
                annual              = annualText,
                modifier            = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))

            EconomyCard()

            Spacer(Modifier.height(24.dp))

            // Knapp til værdata
            Button(
                onClick = onWeatherClick,
                Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Cloud, contentDescription = null, Modifier.size(20.dp), tint = Color.Black)
                Spacer(Modifier.width(8.dp))
                Text("Se værdata")
            }
        }
    }
}

// 2) Container-Composable som henter fra ViewModel
@Composable
fun HomeProfileScreen(
    dataViewModel: CalculationViewModel,
    onMenuClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onHomeClick: () -> Unit = {}
) {
    // Nå antas nextHourProduction og averageDailyProduction er Double
    val nextHour: Double? = dataViewModel.nextHourProductionNY.value
    val annual: Double?   = dataViewModel.averageDailyProduction.value
    val tomorrow: Double? = dataViewModel.productionTomorrow.value
    val dayAfterTomorrow: Double? = dataViewModel.productionDayAfterTomorrow.value
    val restOfDay = dataViewModel.productionRestOfDay.value

    HomeProfileScreenContent(
        nextHourValue   = nextHour,
        restOfDayValue    = restOfDay,
        tomorrowValue = tomorrow,
        annualValue     = annual,
        datAfterTomorrowValue = dayAfterTomorrow,
        onMenuClick     = onMenuClick,
        onSettingsClick = onSettingsClick,
        onWeatherClick  = onWeatherClick,
        onHomeClick     = onHomeClick
    )
}



@Composable
private fun EnergyCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "Energi-ikon",
                    tint = Color(0xFFFFA000),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Total energi produsert",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "2,450 kWh",
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Composable
fun ProductionCard(
    nextHourProduction: String = "25kWh",
    restOfDay: String = "8.5 kWh",
    nextDays: String = "34.2 kWh",
    tomorrow: String = "2455 kWh",
    dayAfterTomorrow: String = "278",
    annual: String = "3,200 kWh",
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = CardDefaults.shape,
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Overskrift med ikon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = "Kalender-ikon",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Forventet produksjon",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(12.dp))

            // Hver linje som egen Row
            ProductionLine(label = "Neste time", value = nextHourProduction)
            ProductionLine(label = "Resten av dagen", value = restOfDay)
            ProductionLine(label = "I morgen", value = tomorrow)
            ProductionLine(label = "Over i morgen", value = dayAfterTomorrow)
            ProductionLine(label = "Årlig Gjennomsnitt", value = annual)
        }
    }
}

@Composable
fun EconomyCard(
    moneySaved: String = "4,900 NOK",
    totalSupport: String = "12,500 NOK",
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Tittelrad med ikon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AttachMoney,
                    contentDescription = "Penge-ikon",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Økonomisk oversikt",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(12.dp))

            // Hver linje som egen Row med label + verdi
            ProductionLine(label = "Penger spart", value = moneySaved)
            ProductionLine(label = "Total støtte", value = totalSupport)
        }
    }
}

@Composable
private fun ProductionLine(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold
            )
        )
    }
}


// 3) Preview på Content – fungerer uten ViewModel
@Preview(showBackground = true)
@Composable
fun HomeProfileScreenPreview() {
    Team5_solcellerTheme {
        HomeProfileScreenContent(
            nextHourValue   = 12.34,
            restOfDayValue  =  8.50,
            tomorrowValue   = 2344.0,
            datAfterTomorrowValue = 800.0,
            annualValue     = 3200.0,
            onMenuClick     = {},
            onSettingsClick = {},
            onWeatherClick  = {},
            onHomeClick     = {}
        )
    }
}