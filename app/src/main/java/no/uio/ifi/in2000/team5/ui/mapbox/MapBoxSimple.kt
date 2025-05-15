package no.uio.ifi.in2000.team5.ui.mapbox



import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mapbox.geojson.Geometry
import com.mapbox.geojson.Point
import com.mapbox.geojson.Polygon
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.GenericStyle
import com.mapbox.maps.extension.compose.style.rememberStyleState
import com.mapbox.maps.interactions.FeatureState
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
                            // send error message if no panels fit an returns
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


