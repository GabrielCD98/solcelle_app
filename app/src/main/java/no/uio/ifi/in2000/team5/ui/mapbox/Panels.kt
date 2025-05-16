package no.uio.ifi.in2000.team5.ui.mapbox

import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team5.model.polygon.PolygonData

@Composable
fun PanelFitEditor(polygonData: PolygonData, onUpdate: (Int) -> Unit) {
    // Create a vertical column layout with padding
    Column(modifier = Modifier.padding(16.dp)) {

        // Display the polygon ID (for identification)
        Text("Polygon ID: ${polygonData.id}")

        // Show the calculated maximum number of panels that can fit
        Text("Max Panels: ${polygonData.maxPanels}")

        // Store the input field value as a string
        var panelInput by remember { mutableStateOf(polygonData.userPanels.toString()) }

        // Text field to allow user to change how many panels they want to install
        OutlinedTextField(
            value = panelInput,
            onValueChange = {
                panelInput = it // update the local input state
                val value = it.toIntOrNull() // try to parse input as Int

                // If input is a valid number and doesn't exceed maxPanels, notify parent
                if (value != null && value <= polygonData.maxPanels) {
                    onUpdate(value)
                }
            },
            label = { Text("Panels to place") }, // field label
            isError = panelInput.toIntOrNull()?.let { it > polygonData.maxPanels } ?: false // mark as error if user input exceeds max
        )
    }
}
