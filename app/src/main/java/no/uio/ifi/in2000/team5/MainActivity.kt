package no.uio.ifi.in2000.team5


import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import no.uio.ifi.in2000.team5.data.repository.ProfilesRepository
import no.uio.ifi.in2000.team5.model.profile.Profile
import no.uio.ifi.in2000.team5.ui.calculation.CalculationViewModel
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel
import no.uio.ifi.in2000.team5.ui.home.HomeProfileScreen
import no.uio.ifi.in2000.team5.ui.home.WeatherDataScreen
import no.uio.ifi.in2000.team5.ui.mapbox.RoofViewModel
import no.uio.ifi.in2000.team5.ui.profile.ProfileListScreen
import no.uio.ifi.in2000.team5.ui.savings.SavingsViewModel
import no.uio.ifi.in2000.team5.ui.screens.main.MainScreenWithMap
import no.uio.ifi.in2000.team5.ui.search.SearchScreenAddress
import no.uio.ifi.in2000.team5.ui.search.SearchViewModel
import no.uio.ifi.in2000.team5.ui.theme.Team5SolarTheme

// This is the main activity of the app. It sets up the navigation and the main screen.
class MainActivity : ComponentActivity() {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Activity's own viewModels (not necessarily used directly in Composable)
        val frostModel: FrostViewModel by viewModels()
        val searchModel: SearchViewModel by viewModels()
        val dataViewModel: CalculationViewModel by viewModels()
        // Note: We load the composable-level RoofViewModel using viewModel() in Composable
        val savingsViedModel: SavingsViewModel by viewModels()
        enableEdgeToEdge()

        setContent {
            Team5SolarTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "SearchScreenAddress"
                    ) {
                        // Address search
                        composable("SearchScreenAddress") {
                            SearchScreenAddress(
                                navController = navController,
                                viewModel = searchModel,

                                )
                        }

                        // Map without profile
                        composable(
                            route = "map/{lat}/{lng}/{city}",
                            arguments = listOf(
                                navArgument("lat") { type = NavType.StringType },
                                navArgument("lng") { type = NavType.StringType },
                                navArgument("city") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val lat = entry.arguments!!.getString("lat")!!.toDouble()
                            val lng = entry.arguments!!.getString("lng")!!.toDouble()
                            val city = entry.arguments!!.getString("city")!!

                            MainScreenWithMap(
                                frostViewModel = frostModel,
                                roofViewModel = viewModel(),            // Composable-level
                                navController = navController,
                                city = city,
                                lng = lng,
                                lat = lat
                            )
                        }

                        // Map with profile
                        composable(
                            route = "map/{lat}/{lng}/{city}/{profileName}",
                            arguments = listOf(
                                navArgument("lat") { type = NavType.StringType },
                                navArgument("lng") { type = NavType.StringType },
                                navArgument("city") { type = NavType.StringType },
                                navArgument("profileName") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val lat = entry.arguments!!.getString("lat")!!.toDouble()
                            val lng = entry.arguments!!.getString("lng")!!.toDouble()
                            val city = entry.arguments!!.getString("city")!!
                            val profileName = entry.arguments!!.getString("profileName")!!

                            // Composable-level ViewModel, consistent with PanelMenuOverlay
                            val vm: RoofViewModel = viewModel()

                            // Load profile and restore state
                            val profile: Profile = ProfilesRepository
                                .loadProfiles(this@MainActivity)
                                .first { it.name == profileName }
                            vm.loadProfile(profile)
                            MainScreenWithMap(
                                frostViewModel = frostModel,
                                roofViewModel = vm,
                                navController = navController,
                                city = city,
                                lng = lng,
                                lat = lat
                            )
                        }

                        composable(
                            route = "homeProfileScreen/{profileName}/{profileCity}",
                            arguments = listOf(
                                navArgument("profileName") { type = NavType.StringType },
                                navArgument("profileCity") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val profileName = backStackEntry.arguments!!.getString("profileName")!!
                            val profileCity = backStackEntry.arguments!!.getString("profileCity")!!
                            HomeProfileScreen(
                                profileName = profileName,
                                dataViewModel = dataViewModel,
                                savingsViewModel = savingsViedModel,
                                onSettingsClick = { /* … */ },
                                onWeatherClick = {
                                    frostModel.setLoc(profileCity)
                                    frostModel.getWeatherData()
                                    navController.navigate("WeatherScreen")
                                },
                                onHomeClick = { navController.navigate("profilesList") },
                                onNewSearchClick = { navController.navigate("SearchScreenAddress") },
                            )
                        }
                        composable("WeatherScreen") {
                            WeatherDataScreen(
                                frostModel = frostModel,
                                navController = navController
                            )
                        }
                        //Profile list
                        composable("profilesList") {
                            ProfileListScreen(navController)
                        }
                    }
                }
            }
        }
    }
}

