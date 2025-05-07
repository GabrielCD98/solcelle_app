package no.uio.ifi.in2000.team5.ui.mapbox

// do not remove unused imports before checking on Markus

import android.util.Log
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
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
import no.uio.ifi.in2000.team5.utility.calculations.area.PanelCalculator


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
                zoom(13.0)
                center(Point.fromLngLat(long, lat))
            }
        }
    )
}




// list if addresses of selected roofs
@Composable
fun RoofListView(roofMap: Map<Int, Roof>) {
    Column {
        Text("Selected Roofs (${roofMap.size}):", style = MaterialTheme.typography.titleMedium)
        for ((_, roof) in roofMap) {
            Text("FID ${roof.fid}, Egnethet: ${roof.egnethet}")
        }
    }
}


@Composable
fun RoofMapScreen(
    long: Double,
    lat: Double,
    viewModel: RoofViewModel = viewModel()
) {
    Column(Modifier.fillMaxSize()) {
        // Map gets most of the screen, but not all
        Box(modifier = Modifier.weight(1f)) {
            MapWithPolygonClick(long, lat, selectedRoofIds = viewModel.roofMap.keys,
                onRoofClicked = viewModel::toggleRoof)
        }

        // List gets some space at the bottom
        RoofListView(viewModel.roofMap)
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
