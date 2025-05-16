package no.uio.ifi.in2000.team5.ui.screens.main.overlays

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import no.uio.ifi.in2000.team5.data.repository.PanelsRepository
import no.uio.ifi.in2000.team5.data.repository.ProfilesRepository
import no.uio.ifi.in2000.team5.model.profile.Profile
import no.uio.ifi.in2000.team5.model.roof.Roof
import no.uio.ifi.in2000.team5.model.solarPanel.SolarPanel
import no.uio.ifi.in2000.team5.model.solarPanel.SolarPanelTypes
import no.uio.ifi.in2000.team5.ui.mapbox.RoofViewModel
import no.uio.ifi.in2000.team5.ui.screens.main.common.RoofMenuSlideBar

// This file is used to display the panel menu overlay in the app
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelMenuOverlay(
    roofs: List<Roof>,
    selectedRoofIds: Set<Int>,
    onPanelTypeChange: (SolarPanelTypes) -> Unit,
    onCountChange: (Roof, Int) -> Unit,
    navController: NavController,
    longitude: Double,
    latitude: Double,
    city: String,
    modifier: Modifier = Modifier
) {
    val roofViewModel: RoofViewModel = viewModel()
    val context = LocalContext.current
    var profileName by rememberSaveable { mutableStateOf(roofViewModel.currentProfileName ?: "") }
    var showMaxLengthError by remember { mutableStateOf(false) }
    val panels = PanelsRepository.panelList
    val defaultPanel: SolarPanel =
        roofViewModel.currentPanelType ?: PanelsRepository.getDefaultPanel()
    var selectedPanel by remember { mutableStateOf(defaultPanel) }
    var expandedDropdown by remember { mutableStateOf(false) }
    var useBetter by remember { mutableStateOf(selectedPanel.name == PanelsRepository.panelList[1].name) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 500.dp),
        color = Color.Black.copy(alpha = 0.8f),
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
    ) {

        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            // Upper content
            OutlinedTextField(
                value = profileName,
                onValueChange = { new ->
                    if (new.length <= 15) {
                        profileName = new
                        showMaxLengthError = false
                    } else {
                        showMaxLengthError = true
                    }
                },
                textStyle = TextStyle(Color.White),
                label = { Text("Profilnavn") },
                singleLine = true,
                maxLines = 1,
                isError = showMaxLengthError,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .onFocusChanged { }
            )

            if (showMaxLengthError) {
                Text(
                    text = "Maks 15 bokstaver",
                    color = Color.Red,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .padding(start = 16.dp, bottom = 8.dp)
                )
            }

            ExposedDropdownMenuBox(
                expanded = expandedDropdown,
                onExpandedChange = { expandedDropdown = !expandedDropdown },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                TextField(
                    value = selectedPanel.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Velg paneltype") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedDropdown) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedDropdown,
                    onDismissRequest = { expandedDropdown = false }
                ) {
                    panels.forEach { panel ->
                        DropdownMenuItem(
                            text = { Text(panel.name) },
                            onClick = {
                                selectedPanel = panel
                                useBetter = panel.name == PanelsRepository.panelList[1].name
                                onPanelTypeChange(
                                    if (panel.name == PanelsRepository.panelList[1].name)
                                        SolarPanelTypes.FU_420M
                                    else
                                        SolarPanelTypes.FU_410M
                                )
                                expandedDropdown = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {

                    val profile = Profile(
                        name = profileName,
                        panelType = selectedPanel,
                        roofs = roofViewModel.roofMap.values.toList(),
                        latitude = latitude,
                        longitude = longitude,
                        city = city
                    )
                    roofViewModel.currentProfileName?.let { existing ->
                        ProfilesRepository.deleteProfile(context, existing)
                        ProfilesRepository.saveProfile(context, profile)
                        Toast.makeText(context, "Profil oppdatert", Toast.LENGTH_SHORT).show()
                    } ?: run {
                        if (ProfilesRepository.saveProfile(context, profile))
                            Toast.makeText(context, "Profil lagret", Toast.LENGTH_SHORT).show()
                        else
                            Toast.makeText(
                                context,
                                "Profilnavn finnes fra før",
                                Toast.LENGTH_SHORT
                            )
                                .show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text("Lagre profil")
            }

            Spacer(Modifier.height(12.dp))

            // List of roofs
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(roofs) { roof ->
                    RoofMenuSlideBar(
                        roof = roof,
                        isSelected = selectedRoofIds.contains(roof.fid),
                        panelCount = roof.panelCount,
                        onCountChange = { _, newCount ->
                            onCountChange(roof, newCount)
                        },
                        onRoofToggle = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }
            Button(
                onClick = { navController.navigate("profilesList") },
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (10).dp)
            ) { Text("Til profiler") }
        }
    }
}



