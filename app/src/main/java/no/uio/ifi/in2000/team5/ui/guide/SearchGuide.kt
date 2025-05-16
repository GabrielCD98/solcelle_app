package no.uio.ifi.in2000.team5.ui.guide

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun GuideScreen(
    onFinish: () -> Unit
) {
    // Current guide step (0-based index)
    var page by remember { mutableIntStateOf(0) }

    // List of drawable resources for each guide image
    val images = listOf(
        R.drawable.hs1,    // First updated picture with marking integrated
        R.drawable.hs2,    // Second updated picture
        R.drawable.hs3     // Third updated picture
    )

    // Corresponding overlay texts centered on each image
    val captions = listOf(
        "Skriv inn ønsket adresse",
        "Trykk på ønsket adresse",
        "Trykk på Finn bolig"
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
            colorFilter = ColorFilter.tint(
                Color.Black.copy(alpha = 0.3f),
                blendMode = BlendMode.Darken
            )
        )

        // Overlay the instructional text at the center
        Text(
            text = "${page + 1}/3\n" + captions[page],
            fontSize = 24.sp,
            color = Color.Red,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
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
                .padding(bottom = 80.dp)
        ) {
            Text(if (page < images.lastIndex) "Neste" else "Ferdig")
        }
    }
}