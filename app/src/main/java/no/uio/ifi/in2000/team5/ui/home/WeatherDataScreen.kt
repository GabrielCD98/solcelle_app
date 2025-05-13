package no.uio.ifi.in2000.team5.ui.home



import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel
import no.uio.ifi.in2000.team5.ui.frost.WeatherCard

fun monthMap(): Map<String, String> {
    return mapOf(
        "01" to "Jan",
        "02" to "Feb",
        "03" to "Mars",
        "04" to "Apr",
        "05" to "Mai",
        "06" to "Juni",
        "07" to "Juli",
        "08" to "Aug",
        "09" to "Sept",
        "10" to "Okt",
        "11" to "Nov",
        "12" to "Des")
}
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherDataScreen(
    frostModel: FrostViewModel,
) {
    val uiState by frostModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        frostModel.setLoc("Oslo, Norway")
        frostModel.getWeatherData()
    }


    val frostUiState by frostModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            //.padding(innerPadding)
            .padding(horizontal = 16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Værdata for ",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Gjennomsnittsdata",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        Table(
            temp = frostUiState.meanTemps,
            cloud = frostUiState.meanCloud,
            snow = frostUiState.meanSnow
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Værvarsel",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (frostUiState.data == null) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .align(Alignment.CenterHorizontally)
                    .semantics { contentDescription = "Laster værvarsel" }
            )
        } else {
            frostUiState.data!!.forEach { tSeries ->
                WeatherCard(tSeries)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(64.dp)) // Extra space before bottom bar
    }

}
@Composable
fun BottomBarButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .height(48.dp)
            .defaultMinSize(minWidth = 100.dp)
            .padding(horizontal = 4.dp),
        colors = ButtonDefaults.textButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}