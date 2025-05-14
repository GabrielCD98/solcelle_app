package no.uio.ifi.in2000.team5.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp




private val BottomBarHeight = 56.dp

@Composable
fun SegmentedBottomBar(
    onPanelClick:   () -> Unit,
    onSavingsClick: () -> Unit,
    onWeatherClick: () -> Unit,
    modifier:       Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BottomBarHeight)
            .background(Color.Black)
            .semantics {
                contentDescription =
                    "Bottom navigation: Panel, Savings, Weather"
            },
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        listOf(
            "Panel"   to onPanelClick,
            "Savings" to onSavingsClick,
            "Weather" to onWeatherClick
        ).forEach { (label, action) ->
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { action() }
                    .semantics {
                        role = Role.Tab
                        contentDescription = label
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            BorderStroke(1.dp, Color.White),
                            RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text  = label.uppercase(),
                        color = Color.White,
                        style = MaterialTheme
                            .typography.bodyLarge
                            .copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
