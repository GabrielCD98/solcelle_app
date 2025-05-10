package no.uio.ifi.in2000.team5.ui.profile

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team5.R
import no.uio.ifi.in2000.team5.data.repository.ProfilesRepository
import no.uio.ifi.in2000.team5.model.profile.Profile

@Composable
fun ProfileListScreen(navController: NavController) {
    val context = LocalContext.current
    var profiles by remember { mutableStateOf(ProfilesRepository.loadProfiles(context)) }

    // Definer fargen én gang for gjenbruk:
    val boxBaseColor = Color(0xFF010634)

    Box(modifier = Modifier.fillMaxSize()) {
        // Bakgrunnsbilde (samme som i SearchScreenAddress)
        Image(
            painter = painterResource(id = R.drawable.background_search_address),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            val availableHeight = maxHeight

            // Plasser listen i midten av skjermen
            LazyColumn(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 500.dp)
                    .fillMaxWidth(0.8f)
                    .heightIn(max = availableHeight - 100.dp)
            ) {
                items(profiles, key = { it.name }) { profile ->
                    ProfileItem(
                        profile = profile,
                        onDelete = {
                            val removed = ProfilesRepository.deleteProfile(context, profile.name)
                            if (removed) profiles = ProfilesRepository.loadProfiles(context)
                        }
                    )
                }
            }

            // "Legg til ny profil"-knappen nederst med #010634
            Button(
                onClick = { navController.navigate("SearchScreenAddress") },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .widthIn(min = 200.dp, max = 300.dp),
                shape = RoundedCornerShape(8.dp), // Matching SearchScreenAddress buttons
                colors = ButtonDefaults.buttonColors(
                    containerColor = boxBaseColor.copy(alpha = 0.8f),
                    contentColor = Color.White
                )
            ) {
                Text("Legg til ny profil")
            }
        }
    }
}

@Composable
fun ProfileItem(
    profile: Profile,
    onDelete: () -> Unit
) {
    // Samme base-farge som resten
    val boxBaseColor = Color(0xFF010634)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp) // Minimalt mellomrom mellom elementer
            .background(
                color = boxBaseColor.copy(alpha = 0.8f),
                shape = RoundedCornerShape(4.dp) // Redusert avrunding i hjørnene
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(8.dp), // Matching SearchScreenAddress buttons
                colors = ButtonDefaults.buttonColors(
                    containerColor = boxBaseColor,
                    contentColor = Color.White
                )
            ) {
                Text("Slett profil")
            }
        }
    }
}
