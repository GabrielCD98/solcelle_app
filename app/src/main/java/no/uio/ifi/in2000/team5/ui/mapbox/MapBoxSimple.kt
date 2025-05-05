package no.uio.ifi.in2000.team5.ui.mapbox

// do not remove unused imports before checking on Markus

import android.os.Bundle
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.mapbox.maps.interactions.FeaturesetFeature
import org.json.JSONObject

import androidx.lifecycle.viewmodel.compose.viewModel



// takes in the coordinates of the location to be shown on the map as double values
@OptIn(MapboxExperimental::class)
@Composable
fun MapBoxBasic(long: Double, lat: Double) {



    // ignore this
    MapboxMap(
        Modifier.fillMaxSize(),
        style = {
            GenericStyle(
                style = "mapbox://styles/gabricd/cma491e7q002v01slhuhacgnn",
                styleState = rememberStyleState {
                    styleInteractionsState.onLayerClicked(id = "fargelagt-v0-wgs84-del-1-spli-6617ya") { featureFeature, _ ->
                        featureFeature.setFeatureState(
                            FeatureState {
                                addBooleanState("state", true)
                            }
                        )
                        return@onLayerClicked true
                    }
                }
            )
        }
    )
}

    // lauches the mapbox map
    @OptIn(MapboxExperimental::class)
    @Composable
    fun MapWithPolygonClick(
        long: Double,
        lat: Double,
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
                            id = "fargelagt-v0-wgs84-del-1-spli-6617ya"
                        ) { fsFeature, _ ->
                            val props = fsFeature.properties
                            val roof = makeRoofFromProps(props)

                            onRoofClicked(roof) // pass it back to ViewModel

                            Toast.makeText(
                                context,
                                "FID=${roof.fid}, Egnethet=${roof.egnethet}, Helning=${"%.1f".format(roof.helningMean)}°",
                                Toast.LENGTH_LONG
                            ).show()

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
            MapWithPolygonClick(long, lat, onRoofClicked = viewModel::addRoof)
        }

        // List gets some space at the bottom
        RoofListView(viewModel.roofMap)
    }
}




// this returns a Roof object from a JSONObject with all properties
// We get the JSONObject when clicking the polygon in mapbox map
fun makeRoofFromProps(props: JSONObject): Roof {
    // change to props.optInt() for 0 values if the key is not present
    return Roof(
        fid = props.getInt("FID"),
        helningMean = props.getDouble("helning_mean"),
        retningMean = props.getDouble("retning_mean"),
        area = props.getDouble("area"),
        perimeter = props.getDouble("perimeter"),
        egnethet = props.getDouble("Egnethet")
    )
}

