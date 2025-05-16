package no.uio.ifi.in2000.team5.ui.guide


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text



import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team5.R

@Composable
fun GuideMap(
    onFinish: () -> Unit
) {
    // Current guide step (0-based index)
    var page by remember { mutableIntStateOf(0) }

    // List of drawable resources for each guide image
    val images = listOf(
        R.drawable.map1,    // First updated picture with marking integrated
        R.drawable.map_to_panel,    // Second updated picture
        R.drawable.map_panel,
        R.drawable.map_choose_name,
        R.drawable.map_save_profile,
        R.drawable.map_to_profile,
        R.drawable.map_hjem,
    )

    // Corresponding overlay texts centered on each image
    val captions = listOf(
        "Trykk for å velge/fjerne takflater for solcellepanel",
        "Gå til paneler",
        "Velg antall solcellepaneler per takflate",
        "Lag navn for profil",
        "Lagre profil",
        "Gå til lagrede profiler",
        "Velg profil",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Display the guide image, scaled to fit inside the screen
        Image(
            painter = painterResource(id = images[page]),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
            colorFilter   = ColorFilter.tint(
                Color.Black.copy(alpha = 0.3f),
                blendMode = BlendMode.Darken
            )
        )



        // Overlay the instructional text at the center
        Text(
            text = "${page+1}/${images.size}\n" + captions[page]  ,
            fontSize = 24.sp,
            color = Color.Red,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
        )

        // "Neste" or "Ferdig" button at the bottom center
        Button(
            onClick = {
                if (page < images.lastIndex) {
                    page++
                } else {
                    onFinish()
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 120.dp)

        ) {
            Text(if (page < images.lastIndex) "Neste" else "Ferdig")
        }
    }
}