package no.uio.ifi.in2000.team5.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel
import no.uio.ifi.in2000.team5.ui.frost.WeatherCard
import no.uio.ifi.in2000.team5.ui.search.BackgroundImage

// This file is used to display the weather data screen in the app
fun monthMap(): Map<String, String> {
    return mapOf(
        "01" to "Jan",
        "02" to "Feb",
        "03" to "Mars",
        "04" to "Apr",
        "05" to "Mai",
        "06" to "Juni",
        "07" to "Juli",
        "08" to "Aug",
        "09" to "Sept",
        "10" to "Okt",
        "11" to "Nov",
        "12" to "Des"
    )
}

// This function is used to display the weather data screen in the app
@Composable
fun WeatherDataScreen(
    frostModel: FrostViewModel,
    navController: NavHostController,
) {
    val frostUiState by frostModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-screen background
        BackgroundImage()

        // Transparent Scaffold laid on top of it
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Top
                ) {
                    Button(
                        onClick = {
                            // goes back to the previous screen (homeProfileScreen)
                            navController.navigateUp()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black.copy(alpha = 0.7f),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Tilbake")
                    }
                }
            }
        ) { innerPadding ->
            //Scrollable content over the background
            Column(
                modifier = Modifier
                    .padding(innerPadding)          // keep above bottom bar
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Værdata",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Gjennomsnittsdata",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(12.dp))

                // Your table of monthly data
                Table(
                    temp = frostUiState.meanTemps,
                    cloud = frostUiState.meanCloud,
                    snow = frostUiState.meanSnow
                )

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Værvarsel",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(12.dp))

                if (frostUiState.data == null) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                } else {
                    frostUiState.data!!.forEach { tSeries ->
                        WeatherCard(tSeries)
                        Spacer(Modifier.height(12.dp))
                    }
                }

                Spacer(Modifier.height(64.dp))
            }
        }
    }
}
