package no.uio.ifi.in2000.team5.ui.mapbox

// do not remove unused imports before checking on Markus

import android.annotation.SuppressLint
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapbox.geojson.Feature
import com.mapbox.geojson.Point
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.Style // this is needed if we decide to use the default mapbox styles
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.GenericStyle
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.extension.compose.style.rememberStyleState
import com.mapbox.maps.interactions.FeatureState
import org.json.JSONObject

import com.mapbox.geojson.Polygon

import androidx.lifecycle.viewmodel.compose.viewModel
import com.mapbox.geojson.Geometry
import no.uio.ifi.in2000.team5.data.repository.PanelsRepository
import no.uio.ifi.in2000.team5.model.Profile.Profile
import no.uio.ifi.in2000.team5.model.SolarPanel.SolarPanel
import no.uio.ifi.in2000.team5.utility.calculations.area.PanelCalculator
import no.uio.ifi.in2000.team5.utility.calculations.solarenergy.CalculationViewModel


// Launches a Mapbox map focusing on given coordinates, toggles roof selection on polygon click
@OptIn(MapboxExperimental::class)
@Composable
fun MapWithPolygonClick(
    long: Double,
    lat: Double,
    selectedRoofIds: Set<Int>,
    onRoofClicked: (Roof) -> Unit
) {
    val context = LocalContext.current

    MapboxMap(
        modifier = Modifier.fillMaxSize(),
        style = {
            GenericStyle(
                style = "mapbox://styles/gabricd/cma491e7q002v01slhuhacgnn",
                styleState = rememberStyleState {
                    styleInteractionsState.onLayerClicked(
                        id = "fargelagt-v0-wgs84-del-1-spli-6617ya copy 1"
                    ) { feature, _ ->
                        val roof = makeRoofFromProps(feature.properties, feature.geometry)
                        val wasSelected = selectedRoofIds.contains(roof.fid)

                        onRoofClicked(roof) // toggles in ViewModel

                        // Update polygon visual state based on new selection
                        feature.setFeatureState(
                            FeatureState { addBooleanState("state", !wasSelected) }
                        )

                        // 2) Get the raw geometry and cast to Polygon

                        // TODO this is for testing only, remove later
                        // Show toast
                        val message = if (!wasSelected) {
                            "Selected roof ID ${roof.fid}"
                        } else {
                            "Deselected roof ID ${roof.fid}"
                        }
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()

                        true
                    }
                }
            )
        },
        mapViewportState = rememberMapViewportState {
            setCameraOptions {
                zoom(18.3)
                center(Point.fromLngLat(long, lat))
            }
        }
    )
}


@Composable
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("RememberReturnType")
fun RoofMapScreen(
    long: Double,
    lat: Double,
    viewModel: RoofViewModel = viewModel(),
    // solarCalcViewModel: SolarCalcViewModel = viewModel()
) {
    val sliderValues = remember { mutableStateMapOf<Int, Float>() }
    val panels = PanelsRepository.panelList
    var expanded by remember { mutableStateOf(false) }
    var selectedPanel by remember { mutableStateOf(panels.first()) }
    var profileName by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        // Kart-delen
        Box(Modifier.weight(1f)) {
            MapWithPolygonClick(
                long = long,
                lat = lat,
                selectedRoofIds = viewModel.roofMap.keys,
                onRoofClicked = viewModel::toggleRoof
            )
        }

        Spacer(Modifier.height(8.dp))

        // Sliders per takflate i Card
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(8.dp)
        ) {
            viewModel.roofMap.values.forEachIndexed { idx, roof ->
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Takflate ${idx + 1}", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("Areal = ${"%.2f".format(roof.area)} kvm", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))

                        val count = sliderValues.getOrPut(roof.fid) { 0f }
                        Text("Valgt antall: ${count.toInt()}", style = MaterialTheme.typography.bodySmall)
                        Slider(
                            value = count,
                            onValueChange = { sliderValues[roof.fid] = it },
                            valueRange = 0f..roof.area.toFloat(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Dropdown for paneltype
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            TextField(
                value = selectedPanel.name,
                onValueChange = {},
                readOnly = true,
                label = { Text("Velg paneltype") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                panels.forEach { panel ->
                    DropdownMenuItem(
                        text = { Text(panel.name) },
                        onClick = {
                            selectedPanel = panel
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Profilnavn
        OutlinedTextField(
            value = profileName,
            onValueChange = { profileName = it },
            label = { Text("Velg navn på profil") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(8.dp))

        // Lagre-knapp med full logging
        Button(
            onClick = {
                // Bygg profilen, inkl. lat/long
                val profile = Profile(
                    name = profileName,
                    panelType = selectedPanel,
                    latitude = lat,
                    longitude = long,
                    roofs = viewModel.roofMap.values.toList()
                )
                // solarCalcViewModel.setProfile(profile)

                // Logg hele profilen inkl. coords
                Log.d("ProfileBuild", "Profilnavn: '${profile.name}'")
                Log.d(
                    "ProfileBuild",
                    "Adressekoordinater: lat=${profile.latitude}, lon=${profile.longitude}"
                )
                Log.d(
                    "ProfileBuild",
                    "Valgt paneltype: '${profile.panelType.name}', area=${profile.panelType.area}, " +
                            "eff=${profile.panelType.efficiency}, gamma=${profile.panelType.gamma}, Tref=${profile.panelType.Tref}"
                )
                profile.roofs.forEachIndexed { idx, roof ->
                    val count = sliderValues[roof.fid]?.toInt() ?: 0
                    Log.d(
                        "ProfileBuild",
                        "Takflate ${idx + 1}: areal=${"%.2f".format(roof.area)} kvm, " +
                                "helningMean=${"%.2f".format(roof.helningMean)}, " +
                                "retningMean=${"%.2f".format(roof.retningMean)}, " +
                                "panelCount=$count"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Lagre valg")
        }
    }
}



// this returns a Roof object from a JSONObject and Geometry with all properties
// We get the JSONObject when clicking the polygon in mapbox map
fun makeRoofFromProps(props: JSONObject, geom: Geometry): Roof {

    // Check if the geometry is a Polygon}
    val outerRing = if(geom is Polygon) geom.coordinates().firstOrNull() ?: emptyList()
    else emptyList()



    // Extract geometry coords
    // this can be tweaked later if necessary
    val coordPairs = outerRing.map { pt ->
        pt.longitude() to pt.latitude()
    }

    // count of how many panels fit in the polygon
    val pCount = PanelCalculator.estimatePanelsFromPolygon(coordPairs)


    // change to props.optInt() for 0 values if the key is not present
        return Roof(
        fid = props.getInt("FID"),
        helningMean = props.getDouble("helning_mean"),
        retningMean = props.getDouble("retning_mean"),
        area = props.getDouble("area"),
        perimeter = props.getDouble("perimeter"),
        egnethet = props.getDouble("Egnethet"),
        coordPairs = coordPairs,
        panelCount = pCount
    )
}
