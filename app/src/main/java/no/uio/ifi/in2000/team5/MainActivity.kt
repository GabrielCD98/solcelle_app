package no.uio.ifi.in2000.team5

import HomeProfileScreen
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel


import no.uio.ifi.in2000.team5.ui.mapbox.RoofMapScreen
import no.uio.ifi.in2000.team5.ui.home.WeatherDataScreen
import no.uio.ifi.in2000.team5.ui.search.SearchScreenAddress
import no.uio.ifi.in2000.team5.ui.search.SearchViewModel
import no.uio.ifi.in2000.team5.ui.theme.Team5_solcellerTheme
import no.uio.ifi.in2000.team5.utility.calculations.solarenergy.CalculationViewModel
import no.uio.ifi.in2000.team5.ui.home.WeatherDataScreen
import no.uio.ifi.in2000.team5.ui.profile.ProfileListScreen

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val frostModel: FrostViewModel by viewModels()
        val searchModel: SearchViewModel by viewModels()
        val dataViewModel: CalculationViewModel by viewModels() // Opprett no.uio.ifi.in2000.team5.utility.calculations.solarenergy.DataViewModel-instansen
        enableEdgeToEdge()
        setContent {
            Team5_solcellerTheme {
                //MapWithPolygonClick(10.757933,59.911491) SearchScreenAddress();

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    NavHost(

                        navController = navController, startDestination = "SearchScreenAddress"
                    ) {
                        // HovedSkjerm???
                        composable("SearchScreenAddress") {
                            SearchScreenAddress(navController, searchModel,frostModel)
                            // eller: SearchScreenAddress(viewModel = viewModel()) om du vil bruke hented ViewModel
                        }

                        composable("map/{lat}/{lng}") { backStackEntry ->
                            val lat = backStackEntry.arguments?.getString("lat")!!.toDouble()
                            val lng = backStackEntry.arguments?.getString("lng")!!.toDouble()
                            RoofMapScreen(navController, lng, lat)
                        }

                        composable("profilesList") {
                            ProfileListScreen(navController)
                        }

                        // HovedSkjerm???

                        // DataInfoSkjerm
                        composable("WeatherScreen"){
                            WeatherDataScreen(frostModel)
                        }

                        // ProfilSkjermen
                        composable("homeProfileScreen"){
                            HomeProfileScreen(
                                dataViewModel = dataViewModel,
                                onWeatherClick = {
                                    frostModel.getWeatherData()
                                    navController.navigate("WeatherScreen") },
                                onHomeClick = { navController.navigate("HomeScreen") })

                        }

                        // VærdataSkjermen

                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Team5_solcellerTheme {
        Greeting("Android")
    }
}