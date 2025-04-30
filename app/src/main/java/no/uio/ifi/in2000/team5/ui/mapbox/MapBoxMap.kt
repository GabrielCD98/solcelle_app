package no.uio.ifi.in2000.team5.ui.mapbox


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState

@Composable
fun MapWithSearch() {
    // State to hold the text input from the user.
    var coordinateInput by remember { mutableStateOf("") }

    // Create a map viewport state with an initial camera position.
    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            // Initial coordinates: Oslo, Norway.
            val norwayLongitude = 10.7522
            val norwayLatitude = 59.9139
            zoom(4.0)
            center(Point.fromLngLat(norwayLongitude, norwayLatitude))
            pitch(0.0)
            bearing(0.0)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Row with TextField and Button for entering coordinates.
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = coordinateInput,
                onValueChange = { coordinateInput = it },
                label = { Text("Enter coordinates (lat, lng)") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                // Expecting coordinates in the form "lat, lng"
                val parts = coordinateInput.split(",")
                if (parts.size == 2) {
                    val lat = parts[0].trim().toDoubleOrNull()
                    val lng = parts[1].trim().toDoubleOrNull()
                    if (lat != null && lng != null) {
                        // Update the camera to center on the entered coordinates.
                        mapViewportState.setCameraOptions {
                            center(Point.fromLngLat(lng, lat))
                            zoom(13.0) // Adjust zoom as desired.
                        }
                    } else {
                        // Handle invalid number conversion if needed.
                    }
                } else {
                    // Handle invalid input format if needed.
                }
            }) {
                Text("Go")
            }
        }
        // Mapbox map that uses the viewport state.
        MapboxMap(
            mapViewportState = mapViewportState,
            modifier = Modifier.fillMaxSize()
        )
    }
}


