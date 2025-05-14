package no.uio.ifi.in2000.team5.ui.screens.main.overlays

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import no.uio.ifi.in2000.team5.data.repository.PanelsRepository
import no.uio.ifi.in2000.team5.data.repository.ProfilesRepository
import no.uio.ifi.in2000.team5.model.profile.Profile
import no.uio.ifi.in2000.team5.model.solarPanel.SolarPanel
import no.uio.ifi.in2000.team5.model.solarPanel.SolarPanelTypes
import no.uio.ifi.in2000.team5.ui.screens.main.common.RoofMenuSlideBar
import no.uio.ifi.in2000.team5.model.roof.Roof
import no.uio.ifi.in2000.team5.ui.mapbox.RoofViewModel

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PanelMenuOverlay(
    roofs: List<Roof>,
    selectedRoofIds: Set<Int>,
    onRoofToggle: (Roof) -> Unit,
    onTotalCountChange: (Int) -> Unit,
    onPanelTypeChange: (SolarPanelTypes) -> Unit,
    onDismiss: () -> Unit,
    navController: NavController,
    longitude: Double,
    latitude: Double,
    city: String,
    modifier: Modifier = Modifier
) {
    val roofViewModel: RoofViewModel = viewModel()
    val context = LocalContext.current

    var profileName by rememberSaveable { mutableStateOf(roofViewModel.currentProfileName ?: "") }
    val panels = PanelsRepository.panelList
    val defaultPanel: SolarPanel = roofViewModel.currentPanelType ?: PanelsRepository.getDefaultPanel()
    var selectedPanel by remember { mutableStateOf(defaultPanel) }
    var expandedDropdown by remember { mutableStateOf(false) }

    val counts = remember {
        mutableStateMapOf<Int, Int>().apply {
            roofs.forEach { roof -> put(roof.fid, roof.panelCount) }
        }
    }
    var useBetter by remember { mutableStateOf(selectedPanel.name == PanelsRepository.panelList[1].name) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 600.dp),
        color = Color.Black.copy(alpha = 0.8f),
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // ─── Øvre innhold ─────────────────────────────────────────────
            OutlinedTextField(
                value = profileName,
                onValueChange = { profileName = it },
                textStyle = TextStyle(Color.White),
                label = { Text("Profilnavn") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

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
                    counts.forEach { (fid, cnt) -> roofViewModel.updatePanelCount(fid, cnt) }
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
                            Toast.makeText(context, "Profilnavn finnes fra før", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text("Lagre profil")
            }

            Divider(color = Color.White.copy(alpha = 0.5f))
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Standard", color = if (!useBetter) Color.Green else Color.White)
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = useBetter,
                    onCheckedChange = {
                        useBetter = it
                        onPanelTypeChange(if (it) SolarPanelTypes.FU_420M else SolarPanelTypes.FU_410M)
                        selectedPanel = if (it) PanelsRepository.panelList[1] else PanelsRepository.getDefaultPanel()
                    }
                )
                Spacer(Modifier.width(8.dp))
                Text("Better", color = if (useBetter) Color.Green else Color.White)
            }

            Spacer(Modifier.height(12.dp))
            Text("Yearly Estimate:", color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text("...", color = Color.White)

            Spacer(Modifier.height(12.dp))

            // ─── Liste med tak ───────────────────────────────────────────
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(roofs) { roof ->
                    val current = counts.getOrElse(roof.fid) { roof.panelCount }
                    RoofMenuSlideBar(
                        roof = roof,
                        isSelected = selectedRoofIds.contains(roof.fid),
                        panelCount = current,
                        onCountChange = { _, newCount ->
                            counts[roof.fid] = newCount
                            onTotalCountChange(counts.values.sum())
                        },
                        onRoofToggle = onRoofToggle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // ─── Nederste rad med de to boksene ──────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 2.dp,
                        color = Color.Gray.copy(alpha = 0.5f),    // svak grå outline
                        shape = RoundedCornerShape(8.dp)          // samme avrunding som bokser
                    )
                    .padding(10.dp),                              // litt innrykk innenfor kanten
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Daglig produksjon
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Daglig forventet produksjon",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(
                                color = Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "44000 Wh",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Yellow
                        )
                    }
                }

                // Månedlig sparing
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Månedlig forventet sparing",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(
                                color = Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "500,-} kr",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Green
                        )
                    }
                }
            }
        }
    }
}









