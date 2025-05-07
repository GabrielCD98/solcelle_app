package no.uio.ifi.in2000.team5.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team5.ui.theme.Team5_solcellerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDataScreen(
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Værdata") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Tilbake")
                    }
                }
            )
        }
    ) { innerPadding ->
        // Midlertidig UI
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = onBackClick) {
                Text("Tilbake til Hjem")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherDataScreenPreview() {
    Team5_solcellerTheme {
        WeatherDataScreen(onBackClick = {})
    }
}
