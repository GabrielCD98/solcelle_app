package no.uio.ifi.in2000.team5.ui.screens.main

import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.NavHostController
import no.uio.ifi.in2000.team5.ui.screens.main.overlays.PanelMenuOverlay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonDefaults.Icon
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
import androidx.compose.ui.graphics.Color
import no.uio.ifi.in2000.team5.ui.mapbox.RoofViewModel
import no.uio.ifi.in2000.team5.ui.screens.SegmentedBottomBar
import no.uio.ifi.in2000.team5.ui.screens.main.overlays.PanelMenuOverlay
import no.uio.ifi.in2000.team5.ui.calculation.CalculationViewModel
import no.uio.ifi.in2000.team5.ui.screens.main.overlays.WeatherMenuOverlay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.room.util.wrapMappedColumns
import no.uio.ifi.in2000.team5.ui.guide.GuideMap
import no.uio.ifi.in2000.team5.ui.guide.GuideScreen
import no.uio.ifi.in2000.team5.ui.guide.SuitabilityLegend
import no.uio.ifi.in2000.team5.ui.mapbox.MapWithPolygonClick2
import no.uio.ifi.in2000.team5.ui.search.InfoButton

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
    var showWeatherMenu by rememberSaveable { mutableStateOf(false) }

    // Control whether guide is showing
    var showGuide by rememberSaveable { mutableStateOf(false) }
    // Exit guide handler
    val handleGuideFinish = { showGuide = false }

    // VM state
//    val annualWh    by calculationViewModel.annualProductionWh
    val selectedPanel by calculationViewModel.selectedPanel

    Box(Modifier.fillMaxSize()) {
        // 1) Map background
        MapWithPolygonClick2(lng, lat, selectedRoofIds = roofViewModel.roofMap.keys,
            onRoofClicked = roofViewModel::toggleRoof)


        SuitabilityLegend(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp)
        )

        IconButton(
            onClick = {
                // go back to search
                navController.popBackStack(
                    route     = "SearchScreenAddress",
                    inclusive = false
                )
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .offset(y = (40).dp)
                .size(56.dp),  // make it square
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color.Black,
                contentColor   = Color.White
            )
        ) {
            Icon(
                imageVector        = Icons.Default.Home,
                contentDescription = "Tilbake til søk"
            )
        }
        InfoButton(
            onClick = {
                Log.d("SearchMap", "Info tapped")

                showGuide = true
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 80.dp, end = 16.dp)
                .offset(y = (40).dp)


        )

        // 3) Bottom bar toggles
        SegmentedBottomBar(
            modifier    = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-44).dp),
            onPanelClick = {
                showPanelMenu   = !showPanelMenu
                showWeatherMenu = false
            },
            onWeatherClick = {
                frostViewModel.setLoc(city)
                frostViewModel.getWeatherData()
                showWeatherMenu = !showWeatherMenu
                showPanelMenu   = false
            }
        )

        // 4) Panel overlay, with updated signature
        if (showPanelMenu) {

            PanelMenuOverlay(
                roofs               = roofViewModel.roofMap.values.toList(),
                selectedRoofIds     = roofViewModel.roofMap.keys.toSet(),
                onRoofToggle        = { roofViewModel.toggleRoof(it) },
                longitude = lng,
                latitude = lat,
                city = city,
                onTotalCountChange  = { },
                onPanelTypeChange   = { type ->},
                onCountChange       = { roof, count ->
                    roofViewModel.updatePanelCount(roof.fid, count)
                },
                onDismiss           = { showPanelMenu = false },
                navController       = navController,
                modifier            = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = -98.dp)
            )
        }

        if (showWeatherMenu) {
            WeatherMenuOverlay(
                frostViewModel       = frostViewModel,
                loc                   = city,
                onDismiss            = { showWeatherMenu = false },
                navController          = navController,
                modifier              = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = -98.dp)
            )
        }
        if(showGuide) {
            // Show the guide screen
            GuideMap(onFinish = handleGuideFinish)
        }
    }
}
