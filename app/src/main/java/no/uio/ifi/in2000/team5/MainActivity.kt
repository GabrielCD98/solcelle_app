package no.uio.ifi.in2000.team5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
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
import no.uio.ifi.in2000.team5.ui.theme.Team5_solcellerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val model: FrostViewModel by viewModels()
        enableEdgeToEdge()
        setContent {
            Team5_solcellerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController, startDestination = "HomeScreen"
                    ) {
                        composable("HomeScreen") { HomeScreen(navController,model) }
                        composable("WeatherScreen/{loc}") { backStackEntry ->
                            val loc = backStackEntry.arguments?.getString("loc") ?: ""
                            WeatherScreen(loc,model,navController)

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
}}