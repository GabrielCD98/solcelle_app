package no.uio.ifi.in2000.team5.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.Text
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.ui.Alignment.Horizontal

import androidx.lifecycle.ViewModel


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team5.model.TSeries

@Composable
fun WeatherScreen(model: FrostViewModel) {
    val uiState by model.uiState.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.loading -> {
                CircularProgressIndicator()
            }

            uiState.data.isNullOrEmpty() -> {
                Text("No weather data available", fontSize = 18.sp)
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Weather Data",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }

                    items(uiState.data ?: emptyList()) { tSeries ->
                        WeatherCard(tSeries)
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherCard(tSeries: TSeries) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Station: ${tSeries.header.extra.station.shortname}", fontSize = 18.sp)
            Text(text = "Parameter: ${tSeries.header.extra.element.name} (${tSeries.header.extra.element.unit})")
            Text(text = "Sensor ID: ${tSeries.header.id.sensor}")

            tSeries.observations?.firstOrNull()?.let { obs ->
                Text(
                    text = "Latest Observation: ${obs.value} at ${obs.time}",
                    style = MaterialTheme.typography.bodyLarge
                )
            } ?: Text("No observations available", fontSize = 16.sp)
        }
    }
}
