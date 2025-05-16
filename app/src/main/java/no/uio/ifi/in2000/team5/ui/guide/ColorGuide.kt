package no.uio.ifi.in2000.team5.ui.guide

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class SuitabilityLevel(val label: String, val color: Color)

@Composable
fun SuitabilityLegend(
    modifier: Modifier = Modifier,
    boxSize: Dp = 16.dp,
    spacing: Dp = 8.dp,
    padding: Dp = 12.dp
) {
    // Definer nivåene
    val levels = listOf(
        SuitabilityLevel("Godt",    Color.hsl(113f, 0.99f, 0.31f)),
        SuitabilityLevel("Moderat", Color.hsl(57f, 1f, 0.5f)),
        SuitabilityLevel("Ok", Color.hsl(40f,  1f,    0.50f)),
        SuitabilityLevel("Lite", Color.hsl(0f,   1f,    0.54f)),
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Text(
                text = "Egnethet",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            levels.forEach { level ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(boxSize)
                            .background(level.color, shape = RoundedCornerShape(4.dp))
                            .border(1.dp, Color.Black, shape = RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.width(spacing))
                    Text(
                        text = level.label,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}