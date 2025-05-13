package no.uio.ifi.in2000.team5
import no.uio.ifi.in2000.team5.ui.prices.PriceViewModel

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import no.uio.ifi.in2000.team5.data.repository.ProfilesRepository
import no.uio.ifi.in2000.team5.ui.SavingsViewModel
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel
import no.uio.ifi.in2000.team5.ui.home.HomeProfileScreen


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

        // Legg viewModels som klasse-props
        val frostModel: FrostViewModel           by viewModels()
        val searchModel: SearchViewModel         by viewModels()
        val dataViewModel: CalculationViewModel  by viewModels()
        val priceViewModel: PriceViewModel  by viewModels() // brukes ikke enda.
        val savingsViedModel: SavingsViewModel by viewModels()

        enableEdgeToEdge()

        setContent {
            Team5_solcellerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "SearchScreenAddress"
                    ) {
                        // 1) Adresse‐søke‐skjerm
                        composable("SearchScreenAddress") {
                            SearchScreenAddress(
                                navController  = navController,
                                viewModel      = searchModel,
                                frostModel = frostModel
                            )
                        }

                        // 2) Kart‐skjerm med lat/lng
                        composable(
                            route = "map/{lat}/{lng}",
                            arguments = listOf(
                                navArgument("lat") { type = NavType.StringType },
                                navArgument("lng") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val lat = backStackEntry.arguments!!
                                .getString("lat")!!.toDouble()
                            val lng = backStackEntry.arguments!!
                                .getString("lng")!!.toDouble()
                            RoofMapScreen(navController, lng, lat)
                        }

                        // 3) Profil‐liste‐skjerm
                        composable("profilesList") {
                            ProfileListScreen(navController)
                        }

                        // 4) HomeProfile med profileName‐arg
                        composable(
                            route = "homeProfileScreen/{profileName}",
                            arguments = listOf(
                                navArgument("profileName") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val profileName = backStackEntry.arguments!!.getString("profileName")!!

                            HomeProfileScreen(
                                profileName    = profileName,     // ← her
                                dataViewModel  = dataViewModel,
                                savingsViewModel = savingsViedModel,
                                onMenuClick    = { /* … */ },
                                onSettingsClick= { /* … */ },
                                onWeatherClick = {
                                    frostModel.getWeatherData()
                                    navController.navigate("WeatherScreen")
                                },
                                onHomeClick    = {
                                    navController.navigate("profilesList")
                                }
                            )
                        }

                        // 5) Værdata‐skjerm
                        composable("WeatherScreen") {
                            WeatherDataScreen(frostModel)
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