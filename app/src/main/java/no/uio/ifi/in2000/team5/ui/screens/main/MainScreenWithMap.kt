package no.uio.ifi.in2000.team5.ui.screens.main

import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.NavHostController
import no.uio.ifi.in2000.team5.ui.mapbox.RoofMapScreen2
import no.uio.ifi.in2000.team5.ui.screens.main.overlays.PanelMenuOverlay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel
//import no.uio.ifi.in2000.team5.ui.mapbox.RoofMapScreen
import androidx.compose.runtime.LaunchedEffect
import no.uio.ifi.in2000.team5.ui.mapbox.RoofViewModel
import no.uio.ifi.in2000.team5.ui.screens.SegmentedBottomBar
import no.uio.ifi.in2000.team5.ui.screens.main.overlays.PanelMenuOverlay
import no.uio.ifi.in2000.team5.ui.calculation.CalculationViewModel
import no.uio.ifi.in2000.team5.ui.screens.main.overlays.WeatherMenuOverlay

enum class Segment { ROOF, PANEL, SAVINGS, WEATHER }
private val BottomBarHeight = 36.dp


/**
 * Main screen displaying the map, bottom bar, and overlays.
 */

@Composable
fun MainScreenWithMap(
    frostViewModel:       FrostViewModel        = viewModel(),
    roofViewModel:        RoofViewModel         = viewModel(),
    calculationViewModel: CalculationViewModel  = viewModel(),
    navController:        NavController,
    city:            String,
    lng: Double,
    lat: Double
) {
    var showPanelMenu   by rememberSaveable { mutableStateOf(false) }
    var showSavingsMenu by rememberSaveable { mutableStateOf(false) }
    var showWeatherMenu by rememberSaveable { mutableStateOf(false) }

    // VM state
//    val annualWh    by calculationViewModel.annualProductionWh
    val selectedPanel by calculationViewModel.selectedPanel

    Box(Modifier.fillMaxSize()) {
        // 1) Map background
        RoofMapScreen2(lng, lat)

        // 2) Content placeholder
        Column(
            Modifier
                .fillMaxSize()
                .padding(bottom = BottomBarHeight)
        ) {
            when {
                showPanelMenu   -> PanelContent(frostViewModel)
                showSavingsMenu -> SavingsContent(frostViewModel)
                showWeatherMenu -> WeatherContent(frostViewModel)
                else            -> { }
            }
        }

        // 3) Bottom bar toggles
        SegmentedBottomBar(
            modifier    = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-44).dp),
            onPanelClick = {
                showPanelMenu   = !showPanelMenu
                showSavingsMenu = false
                showWeatherMenu = false
            },
            onSavingsClick = {
                showSavingsMenu = !showSavingsMenu
                showPanelMenu   = false
                showWeatherMenu = false
            },
            onWeatherClick = {
                frostViewModel.setLoc(city) //TODO: Må endres til hva enn som kommer inn.
                frostViewModel.getWeatherData()
                showWeatherMenu = !showWeatherMenu
                showPanelMenu   = false
                showSavingsMenu = false
            }
        )

        // 4) Panel overlay, with updated signature
        if (showPanelMenu) {
//            LaunchedEffect(Unit) {
//                calculationViewModel.calculateProductionForRoofs(
//                    roofCount = 0,
//                    address   = "Karl Johans gate 1, Oslo"   //TODO: Get from the actuall search field
//                )
//            }
            PanelMenuOverlay(
                roofs               = roofViewModel.roofMap.values.toList(),
                selectedRoofIds     = roofViewModel.roofMap.keys.toSet(),
                onRoofToggle        = { roofViewModel.toggleRoof(it) },
                longitude = lng,
                latitude = lat,
                city = city,
                onTotalCountChange  = { /* total ->
                    calculationViewModel.calculateProductionForRoofs(
                        roofCount = total,
                        address   = "Karl Johans gate 1, Oslo" //TODO: Get from the actuall search field
                    )
                */},
//                annualProductionWh  = annualWh,
                onPanelTypeChange   = { type ->/*
                    // update panel type then recalc with existing total
                    calculationViewModel.selectPanel(type.toSolarPanel(1.7))
                    val total = roofViewModel.roofMap.keys.size
                    calculationViewModel.calculateProductionForRoofs(
                        roofCount = total,
                        address   = "Karl Johans gate 1, Oslo" //TODO: Get from the actuall search field
                    )
                */},
                onDismiss           = { showPanelMenu = false },
                navController       = navController,
                modifier            = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = -98.dp)
            )
        }

        // 5) Savings & Weather overlays unchanged
        if (showSavingsMenu) {
            SavingsMenuOverlay(
                onDismiss = { showSavingsMenu = false },
                modifier  = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = -98.dp)
            )
        }
        if (showWeatherMenu) {
            WeatherMenuOverlay(
                frostViewModel       = frostViewModel,
//                calculationViewModel = calculationViewModel,
                loc                   = "Oslo", //TODO: Get from the actuall search field
                onDismiss            = { showWeatherMenu = false },
                navController          = navController,
                modifier              = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = -98.dp)
            )
        }
    }
}


@Composable
fun SavingsMenuOverlay(
    onDismiss: () -> Unit,
    modifier:  Modifier = Modifier
) {
    Surface(
        modifier        = modifier
            .fillMaxWidth(),
        tonalElevation  = 4.dp,
        shadowElevation = 8.dp,
        shape           = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Savings menu", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onDismiss) { Text("Close") }
        }
    }
}

@Composable
fun WeatherMenuOverlay(
    onDismiss: () -> Unit,
    modifier:  Modifier = Modifier
) {
    Surface(
        modifier        = modifier
            .fillMaxWidth(),
        tonalElevation  = 4.dp,
        shadowElevation = 8.dp,
        shape           = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Weather menu", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onDismiss) { Text("Close") }
        }
    }
}

// ─── Placeholder “body” Composables ─────────────────────────────────────


@Composable
fun PanelContent(vm: FrostViewModel) {
    Text("Solar panel options go here", Modifier.padding(16.dp))
}

@Composable
fun SavingsContent(vm: FrostViewModel) {
    Text("Economics / savings go here", Modifier.padding(16.dp))
}

@Composable
fun WeatherContent(vm: FrostViewModel) {
    Text("Weather details go here", Modifier.padding(16.dp))
}