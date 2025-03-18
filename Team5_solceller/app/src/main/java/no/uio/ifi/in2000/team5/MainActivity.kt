package no.uio.ifi.in2000.team5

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
import no.uio.ifi.in2000.team5.ui.FrostViewModel
import no.uio.ifi.in2000.team5.ui.WeatherScreen
import no.uio.ifi.in2000.team5.ui.theme.Team5_solcellerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val model: FrostViewModel by viewModels()
        enableEdgeToEdge()
        setContent {
            Team5_solcellerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        WeatherScreen(model)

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