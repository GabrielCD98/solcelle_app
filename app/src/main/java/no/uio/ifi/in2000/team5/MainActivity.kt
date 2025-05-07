package no.uio.ifi.in2000.team5

import HomeProfileScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import no.uio.ifi.in2000.team5.ui.frost.WeatherScreen
import no.uio.ifi.in2000.team5.ui.home.HomeScreen
import no.uio.ifi.in2000.team5.ui.mapbox.MapWithPolygonClick
import no.uio.ifi.in2000.team5.ui.mapbox.RoofMapScreen
import no.uio.ifi.in2000.team5.ui.home.WeatherDataScreen
import no.uio.ifi.in2000.team5.ui.theme.Team5_solcellerTheme
import no.uio.ifi.in2000.team5.utility.calculations.solarenergy.CalculationViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val frostModel: FrostViewModel by viewModels()
        val dataViewModel: CalculationViewModel by viewModels() // Opprett no.uio.ifi.in2000.team5.utility.calculations.solarenergy.DataViewModel-instansen
        enableEdgeToEdge()
        setContent {
            Team5_solcellerTheme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    val navController = rememberNavController()
//                    NavHost(
//                        navController = navController, startDestination = "HomeScreen"
//                    ) {
//                        composable("HomeScreen") {
//                            HomeScreen(navController, frostModel, dataViewModel)
//                        }
//                        composable("WeatherScreen/{loc}") { backStackEntry ->
//                            val loc = backStackEntry.arguments?.getString("loc") ?: ""
//                            WeatherScreen(loc, frostModel, dataViewModel, navController)
//                        }
//                    }
//                }

                //MapWithPolygonClick(10.757933,59.911491)
                RoofMapScreen(10.757933,59.911491)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController, startDestination = "HomeScreen", modifier = Modifier.padding(innerPadding)
                    ) {

                        // HovedSkjerm???
                        composable("HomeScreen") {
                            HomeScreen(navController, frostModel, dataViewModel)
                        }

                        // DataInfoSkjerm
                        composable("WeatherScreen/{loc}") { backStackEntry ->
                            val loc = backStackEntry.arguments?.getString("loc") ?: ""
                            WeatherScreen(loc, frostModel, dataViewModel, navController)
                        }

                        // ProfilSkjermen
                        composable("homeProfileScreen"){
                            HomeProfileScreen(
                                dataViewModel = dataViewModel,
                                onWeatherClick = { navController.navigate("WeatherDataScreen") },
                                onHomeClick = { navController.navigate("HomeScreen") })

                        }

                        // VærdataSkjermen
                        composable("WeatherDataScreen"){
                            WeatherDataScreen(
                                onBackClick = { navController.popBackStack() }
                            )
                        }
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