package no.uio.ifi.in2000.team5.ui.profile

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import no.uio.ifi.in2000.team5.R
import no.uio.ifi.in2000.team5.data.repository.ProfilesRepository
import no.uio.ifi.in2000.team5.model.profile.Profile

// This file is used to display the list of profiles in the app
@SuppressLint("UnusedBoxWithConstraintsScope", "MutableCollectionMutableState")
@Composable
fun ProfileListScreen(navController: NavController) {
    val context = LocalContext.current
    var profiles by remember { mutableStateOf(ProfilesRepository.loadProfiles(context)) }
    val hazeState = remember { HazeState() }
    val verticalPaddingButton = 8.dp

    Box(modifier = Modifier.fillMaxSize()) {
        // Background photo as blur source
        Image(
            painter = painterResource(R.drawable.background_search_address),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .haze(
                    state = hazeState,
                    style = HazeStyle(
                        tint = Color.Transparent,      // no colored scim over the image
                        blurRadius = 20.dp,
                        noiseFactor = 0.05f
                    )
                )
        )

        // Overlay‐container
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Profile‐list
            LazyColumn(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(bottom = verticalPaddingButton + 72.dp)
            ) {
                itemsIndexed(profiles, key = { _, p -> p.name }) { index, profile ->
                    AnimatedProfileItem(
                        profile = profile,
                        onDelete = {
                            val removed = ProfilesRepository.deleteProfile(context, profile.name)
                            if (removed) {
                                profiles = ProfilesRepository.loadProfiles(context)
                            } else {
                                Toast.makeText(context, "Kunne ikke slette", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        },
                        onClick = {
                            navController.navigate("map/${profile.latitude}/${profile.longitude}/${profile.city}/${profile.name}")
                        },
                        onOverviewClick = {
                            navController.navigate("homeProfileScreen/${profile.name}/${profile.city}")
                        },
                        index = index,
                        hazeState = hazeState
                    )
                }
            }

            // Backspace button
            Button(
                onClick = { navController.navigate("SearchScreenAddress") },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = verticalPaddingButton)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Black.copy(alpha = 0.8f),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Text("Tilbake")
            }
        }
    }
}

// This function is used to display each profile item with animation
@Composable
private fun AnimatedProfileItem(
    profile: Profile,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    onOverviewClick: () -> Unit,
    index: Int,
    hazeState: HazeState,
) {
    val visibleState = remember {
        MutableTransitionState(false).apply { targetState = true }
    }
    AnimatedVisibility(
        visibleState = visibleState,
        enter = slideInHorizontally(
            initialOffsetX = { fullWidth -> -fullWidth },
            animationSpec = tween(durationMillis = 300, delayMillis = 100 * index)
        )
    ) {
        ProfileItem(
            profile = profile,
            onDelete = onDelete,
            onClick = onClick,
            onOverviewClick = onOverviewClick,
            hazeState = hazeState
        )
    }
}

// This function is used to display each profile item
@Composable
private fun ProfileItem(
    profile: Profile,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    onOverviewClick: () -> Unit,
    hazeState: HazeState,
) {
    val boxShape = RoundedCornerShape(16.dp)
    val borderColor = Color.White.copy(alpha = 0.2f)

    Box(
        modifier = Modifier
            .hazeChild(state = hazeState)
            .fillMaxWidth()
            .clip(boxShape)
            .background(Black.copy(alpha = 0.6f))
            .border(BorderStroke(1.dp, borderColor), boxShape)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.TopStart
    ) {
        Column(modifier = Modifier.align(Alignment.TopStart)) {
            Text(
                text = profile.name,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Panel: ${profile.panelType.name}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            Text(
                text = "Takflater: ${profile.roofs.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
        Column(
            modifier = Modifier.align(Alignment.TopEnd),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOverviewClick,
                modifier = Modifier.height(40.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Black.copy(alpha = 0.6f),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, borderColor),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text("Vis bolig   ")
            }
            Button(
                onClick = onDelete,
                modifier = Modifier.height(40.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Black.copy(alpha = 0.6f),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, borderColor),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text("Slett bolig")
            }
        }
    }
}







