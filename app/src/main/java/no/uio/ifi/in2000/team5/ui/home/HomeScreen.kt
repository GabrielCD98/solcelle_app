package no.uio.ifi.in2000.team5.ui.home/*
package no.uio.ifi.in2000.team5.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel
import no.uio.ifi.in2000.team5.utility.calculations.solarenergy.CalculationViewModel


@Composable
fun HomeScreen(navController: NavController, frostModel: FrostViewModel, dataViewModel: CalculationViewModel = viewModel()) {
    var location: String by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TextField(
            value = location,
            onValueChange = { location = it },
            maxLines = 3,
            label = { Text("Oppgi addresse eller sted") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            location = location.lowercase()
            frostModel.getWeatherData(location)
            dataViewModel.searchAddress(location)
            // Naviger videre, og send med dataViewModel til WeatherScreen
            navController.navigate("WeatherScreen/${location}")
        }) {
            Text("Hent værvarsel og solcelledata")
        }
    }
}


*/
