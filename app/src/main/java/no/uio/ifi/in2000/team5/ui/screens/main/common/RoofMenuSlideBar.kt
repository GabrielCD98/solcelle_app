package no.uio.ifi.in2000.team5.ui.screens.main.common

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import no.uio.ifi.in2000.team5.model.roof.Roof
import kotlin.math.roundToInt
import androidx.compose.runtime.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun RoofMenuSlideBar(
    roof: Roof,
    isSelected: Boolean,
    panelCount: Int,                         // hoisted from parent
    onCountChange: (Roof, Int) -> Unit,      // called after debounce
    onRoofToggle: (Roof) -> Unit,
    modifier: Modifier = Modifier
) {
    // A scope for launching debounce coroutines
    val coroutineScope = rememberCoroutineScope()
    // Hold the in-flight debounce job
    var debounceJob by remember { mutableStateOf<Job?>(null) }
    // Local slider position, starts from parent-controlled panelCount
    var internalCount by rememberSaveable(roof.fid.toString()) { mutableStateOf(panelCount) }

    Column(
        modifier
            .fillMaxWidth()
            .clickable { onRoofToggle(roof) }
            .padding(vertical = 16.dp)
            .border(2.dp, Color.White, RoundedCornerShape(4.dp))
    ) {
        // Header row with roof number and checkmark
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text("Takflate #${roof.fid}", color = Color.White)
            if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.Green)
            }
        }

        if (isSelected) {
            Spacer(Modifier.height(8.dp))

            Slider(
                value = internalCount.toFloat(),
                onValueChange = { newValue ->
                    internalCount = newValue.roundToInt()

                    // Cancel any pending debounce
                    debounceJob?.cancel()
                    // Launch a new debounce: wait 1s then invoke callback
                    debounceJob = coroutineScope.launch {
                        delay(1000L)
                        onCountChange(roof, internalCount)
                    }
                },
                valueRange = 0f..roof.panelMaxCount.toFloat(),
                steps      = roof.panelMaxCount - 1,
                modifier   = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )

            Text(
                "$internalCount / ${roof.panelMaxCount}",
                color = Color.White,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

