package no.uio.ifi.in2000.team5.ui.mapbox



import android.annotation.SuppressLint
import android.util.Log
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mapbox.geojson.Geometry
import com.mapbox.geojson.Point
import com.mapbox.geojson.Polygon
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.GenericStyle
import com.mapbox.maps.extension.compose.style.rememberStyleState
import com.mapbox.maps.interactions.FeatureState
import no.uio.ifi.in2000.team5.data.repository.PanelsRepository
import no.uio.ifi.in2000.team5.model.profile.Profile
import no.uio.ifi.in2000.team5.data.repository.ProfilesRepository
import no.uio.ifi.in2000.team5.utility.calculations.area.PanelCalculator
import org.json.JSONObject
import java.lang.Math.toRadians
import kotlin.math.cos
import kotlin.math.sin
import no.uio.ifi.in2000.team5.model.roof.Roof

@OptIn(MapboxExperimental::class)
@Composable
fun MapWithPolygonClick2(
    long: Double,
    lat: Double,
    selectedRoofIds: Set<Int>,
    onRoofClicked : (Roof) -> Unit
) {
    val context = LocalContext.current

    // List of all rooftop layer IDs
    val layerIDs = listOf(
        "roofPart1",
        "roofPart2",
        "roofPart3",
        "roofPart4"
    )

    MapboxMap(
        modifier = Modifier.fillMaxSize(),
        style = {
            GenericStyle(
                style = "mapbox://styles/gabricd/cmafm8hqw00vq01s3306fh01l",
                styleState = rememberStyleState {
                    // Register click handler for each layer
                    layerIDs.forEach { layerId ->
                        styleInteractionsState.onLayerClicked(
                            id = layerId
                        ) { feature, _ ->
                            // Convert feature to Roof
                            val roof = makeRoofFromProps(feature.properties, feature.geometry)
                            val wasSelected = selectedRoofIds.contains(roof.fid)

                            if(roof.panelMaxCount == 0) {
                                Toast.makeText(context, "Ikke plass til solcellepaneler på dette taket", Toast.LENGTH_SHORT).show()
                                return@onLayerClicked false // skip if no panels fit
                            }

                            // Update ViewModel
                            onRoofClicked(roof)

                            // Read current boolean state (defaults to false if unset)
                            val current = feature.state.getBooleanState("state") ?: false

                            // Push negated state to style
                            feature.setFeatureState(
                                FeatureState { addBooleanState("state", !current) }
                            )

                            true // consume the click
                        }
                    }
                }
            )
        },
        mapViewportState = rememberMapViewportState {
            setCameraOptions {
                zoom(17.7)
                center(Point.fromLngLat(long, lat))
            }
        }
    )
}


@Composable
fun RoofMapScreen2(
    long: Double,
    lat: Double,
    viewModel: RoofViewModel = viewModel()
) {
    Column(Modifier.fillMaxSize()) {
        // Map gets most of the screen, but not all
        Box(modifier = Modifier.weight(1f)) {
            MapWithPolygonClick2(long, lat, selectedRoofIds = viewModel.roofMap.keys,
                onRoofClicked = viewModel::toggleRoof)
        }
    }
}

// Launches a Mapbox map focusing on given coordinates, toggles roof selection on polygon click
//@OptIn(MapboxExperimental::class)
//@Composable
//fun MapWithPolygonClick(
//    long: Double,
//    lat: Double,
//    onRoofClicked: (Roof) -> Unit
//) {
//    val context = LocalContext.current
//    // List of all rooftop layer IDs
//    val layerIDs = listOf(
//        "roofPart1",
//        "roofPart2",
//        "roofPart3",
//        "roofPart4"
//    )
//
//    MapboxMap(
//        modifier = Modifier.fillMaxSize(),
//        style = {
//            GenericStyle(
//                style = "mapbox://styles/gabricd/cmafm8hqw00vq01s3306fh01l",
//                styleState = rememberStyleState {
//                    // Register click handler for each layer
//                    layerIDs.forEach { layerId ->
//                        styleInteractionsState.onLayerClicked(
//                            id = layerId
//                        ) { feature, _ ->
//                            // Convert feature to Roof
//                            val roof = makeRoofFromProps(feature.properties, feature.geometry)
//                            if(roof.panelMaxCount == 0) {
//                                Toast.makeText(context, "Ikke plass til solcellepaneler på dette taket", Toast.LENGTH_SHORT).show()
//
//                                return@onLayerClicked false // skip if no panels fit
//                            }
//                            // Update ViewModel with toggleRoof function
//                            onRoofClicked(roof)
//
//                            // Read current boolean state (defaults to false if unset)
//                            val current = feature.state.getBooleanState("state") ?: false
//
//                            // marks roof as clickec/unclicked
//                            feature.setFeatureState(
//                                FeatureState { addBooleanState("state", !current) }
//                            )
//
//
//
//                            true // consume the click
//                        }
//                    }
//                }
//            )
//        },
//        mapViewportState = rememberMapViewportState {
//            setCameraOptions {
//                zoom(17.7)
//                center(Point.fromLngLat(long, lat))
//            }
//        }
//    )
//}


//@OptIn(ExperimentalMaterial3Api::class)
//@SuppressLint("RememberReturnType")
//@Composable
//fun RoofMapScreen(
//    navController: NavController,
//    long: Double,
//    lat: Double,
//    viewModel: RoofViewModel = viewModel(),
//) {
//    val context = LocalContext.current
//    val sliderValues = remember { mutableStateMapOf<Int, Float>() }
//    val panels = PanelsRepository.panelList
//    var expanded by remember { mutableStateOf(false) }
//    var selectedPanel by remember { mutableStateOf(panels.first()) }
//    var profileName by remember { mutableStateOf("") }
//
//    Column(Modifier.fillMaxSize()) {
//        // Kart
//        Box(Modifier.weight(1f)) {
//            MapWithPolygonClick(
//                long = long,
//                lat = lat,
//                onRoofClicked = viewModel::toggleRoof
//            )
//        }
//        Spacer(Modifier.height(8.dp))
//
//        // Sliders
//        Column(
//            Modifier
//                .weight(1f)
//                .verticalScroll(rememberScrollState())
//                .padding(8.dp)
//        ) {
//            viewModel.roofMap.values.forEachIndexed { idx, roof ->
//                Card(
//                    Modifier
//                        .fillMaxWidth()
//                        .padding(vertical = 4.dp),
//                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//                ) {
//                    Column(Modifier.padding(12.dp)) {
//                        Text("Takflate ${idx + 1}", style = MaterialTheme.typography.titleMedium)
//                        Spacer(Modifier.height(4.dp))
//                        Text("Areal = ${"%.2f".format(roof.area)} kvm", style = MaterialTheme.typography.bodyMedium)
//                        Spacer(Modifier.height(8.dp))
//
//                        // Les det valgte antall fra roof.panelCount
//                        val count = roof.panelCount.toFloat()
//                        Text("Valgt antall: ${count.toInt()}", style = MaterialTheme.typography.bodySmall)
//
//                        Slider(
//                            value = count,
//                            onValueChange = { newFloat ->
//                                val newCount = newFloat.toInt()
//                                // 1) oppdater UI-slideren ved å skrive tilbake til modellen
//                                viewModel.updatePanelCount(roof.fid, newCount)
//                            },
//                            // Lar deg velge fra 0 til maks antall paneler
//                            valueRange = 0f..roof.panelMaxCount.toFloat(),
//                            steps = roof.panelMaxCount - 1,
//                            modifier = Modifier.fillMaxWidth()
//                        )
//                    }
//                }
//            }
//        }
//        Spacer(Modifier.height(8.dp))
//
//        // Dropdown for paneltype
//        ExposedDropdownMenuBox(
//            expanded = expanded,
//            onExpandedChange = { expanded = !expanded },
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 16.dp)
//        ) {
//            TextField(
//                value = selectedPanel.name,
//                onValueChange = {},
//                readOnly = true,
//                label = { Text("Velg paneltype") },
//                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .menuAnchor()
//            )
//            ExposedDropdownMenu(
//                expanded = expanded,
//                onDismissRequest = { expanded = false }
//            ) {
//                panels.forEach { panel ->
//                    DropdownMenuItem(
//                        text = { Text(panel.name) },
//                        onClick = {
//                            selectedPanel = panel
//                            expanded = false
//                        }
//                    )
//                }
//            }
//        }
//        Spacer(Modifier.height(8.dp))
//
//        // Profilnavn
//        OutlinedTextField(
//            value = profileName,
//            onValueChange = { profileName = it },
//            label = { Text("Velg navn på profil") },
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 16.dp)
//        )
//        Spacer(Modifier.height(8.dp))
//
//        // Lagre-knapp
//        Button(
//            onClick = {
//                val profile = Profile(
//                    name = profileName,
//                    panelType = selectedPanel,
//                    latitude = lat,
//                    longitude = long,
//                    roofs = viewModel.roofMap.values.toList()
//                )
//                val success = ProfilesRepository.saveProfile(context, profile)
//                if (success) {
//                    Toast.makeText(context, "Profil lagret", Toast.LENGTH_SHORT).show()
//                    navController.navigate("profilesList")
//                } else {
//                    Toast.makeText(context, "Profilnavn finnes fra før", Toast.LENGTH_SHORT).show()
//                }
//                // Logg eksisterende profiler...
//            },
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp)
//        ) {
//            Text("Lagre valg")
//        }
//    }
//}
//

// this returns a Roof object from a JSONObject and Geometry with all properties
// We get the JSONObject when clicking the polygon in mapbox map
// Also, Constructs a roof data object from GeoJSON properties and geometry,
// enriching if with precomputed radian and normal vector values.

/**
 * Constructs a Roof data object from GeoJSON properties and geometry,
 * enriching it with precomputed radian values and normal vector components.
 * Adjusts azimuth so that 0° corresponds to north (mathematical bearing).
 */
fun makeRoofFromProps(props: JSONObject, geom: Geometry): Roof {
    // Extract the outer ring of coordinates if geometry is a Polygon
    val outerRing = if (geom is Polygon) geom.coordinates().firstOrNull() ?: emptyList()
    else emptyList()

    // Convert coordinate pairs to a list of longitude-latitude pairs
    val coordPairs = outerRing.map { pt -> pt.longitude() to pt.latitude() }

    // Estimate how many panels fit on the roof
    val pCount = PanelCalculator.estimatePanelsFromPolygon(coordPairs)
    Log.d("Penis", "Panel count: $pCount")
    // Core properties from JSON
    val fid               = props.getInt("FID")
    val slopeMeanDeg      = props.getDouble("helning_mean")
    val directionMeanDeg  = props.getDouble("retning_mean")
    val area              = props.getDouble("area")
    val perimeter         = props.getDouble("perimeter")
    val suitability        = props.getDouble("Egnethet")

    // 'retning_mean' gives the roof's facing direction in degrees clockwise from north
    val correctedAzimuthDeg = directionMeanDeg

    // Precompute radian values
    val slopeRad   = toRadians(slopeMeanDeg)             // slope in radians
    val azimuthRad = toRadians(correctedAzimuthDeg)      // roof azimuth in radians (0=north)      // corrected azimuth in radians (0=north)

    // Compute roof normal vector components
    val normalX = sin(slopeRad) * sin(azimuthRad)
    val normalY = sin(slopeRad) * cos(azimuthRad)
    val normalZ = cos(slopeRad)

    // Log computed geometry for verification
    Log.d(
        "RoofCalc",
        "Roof ID $fid → slope=${"%.1f".format(slopeMeanDeg)}°, " +
                "rawAz=${"%.1f".format(directionMeanDeg)}°, corrAz=${"%.1f".format(correctedAzimuthDeg)}°, " +
                "normal=(x=${"%.3f".format(normalX)}, y=${"%.3f".format(normalY)}, z=${"%.3f".format(normalZ)})"
    )

    // Build and return the enriched Roof object
    return Roof(
        fid = fid,
        slopeMean = slopeMeanDeg,
        directionMean = correctedAzimuthDeg,
        area = area,
        perimeter = perimeter,
        suitability = suitability,
        coordPairs = coordPairs,
        panelCount = pCount,
        panelMaxCount = pCount,
        slopeRad = slopeRad,
        azimuthRad = azimuthRad,
        normalX = normalX,
        normalY = normalY,
        normalZ = normalZ
    )
}


