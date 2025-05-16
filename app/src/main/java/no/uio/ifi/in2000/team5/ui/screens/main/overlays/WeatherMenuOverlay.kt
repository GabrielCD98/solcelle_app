package no.uio.ifi.in2000.team5.ui.screens.main.overlays

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team5.ui.frost.ExpandableCard
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel
import no.uio.ifi.in2000.team5.ui.frost.WeatherCard

// This file is used to display the weather menu overlay in the app
@Composable
fun WeatherMenuOverlay(
    modifier: Modifier = Modifier,
    loc: String,
    onDismiss: () -> Unit,
    frostViewModel: FrostViewModel = viewModel()
) {
    val uiState by frostViewModel.uiState.collectAsState()
    val weatherData = uiState.data

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .heightIn(max = 500.dp),
        color = Black.copy(alpha = 0.5f),
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = Color.White,   // ← make all text/icons default to white
            topBar = {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            }
        ) { paddingValues ->

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "Værvarsel for $loc",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(8.dp))

                if (weatherData.isNullOrEmpty()) {
                    Text("Ingen tilgjengelig data", fontSize = 18.sp)
                } else {
                    weatherData.forEach { tSeries ->
                        WeatherCard(tSeries)
                        Spacer(
                            Modifier
                                .height(12.dp),
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    "Gjennomsnitt- og beregningsdata",
                    style = MaterialTheme.typography.headlineMedium
                )
                ExpandableCard(
                    title = "Gjennomsnittstemperatur",
                    description = "Gjennomsnittlig temperatur",
                    tableData = uiState.meanTemps
                )
                Spacer(Modifier.height(12.dp))
                ExpandableCard(
                    title = "Skydekke",
                    description = "",
                    tableData = uiState.meanCloud
                )
                Spacer(Modifier.height(12.dp))
                ExpandableCard(
                    title = "Snø",
                    description = "",
                    tableData = uiState.meanSnow
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
