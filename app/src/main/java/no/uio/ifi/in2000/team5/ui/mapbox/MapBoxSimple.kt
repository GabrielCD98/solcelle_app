package no.uio.ifi.in2000.team5.ui.mapbox

// do not remove unused imports before checking on Markus

import android.os.Bundle
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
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


// takes in the coordinates of the location to be shown on the map as double values
@OptIn(MapboxExperimental::class)
@Composable
fun MapBoxBasic(long: Double, lat: Double) {

//            MapboxMap(
//                Modifier.fillMaxSize(),
////                style = { MapStyle(style = Style.SATELLITE) }, // Style.SATELLITE gives the newest satelite view
////                style = { MapStyle(style = "mapbox://styles/solscellegjengen/cm9e9aylx00hv01sb4rcv83n2") }, // custom style with satelite. Make sure the custom style is set to the same version
////                style = { MapStyle(style = "mapbox://styles/gabricd/cma491e7q002v01slhuhacgnn") }, // custom style with satelite. Make sure the custom style is set to the same version
//
//
//                mapViewportState = rememberMapViewportState {
//                    setCameraOptions {
//                        zoom(13.0)
//                        center(Point.fromLngLat(long, lat))
//                        pitch(0.0)
//                        bearing(0.0)
//                    }
//                },
//            )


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
    fun MapWithPolygonClick(long: Double, lat: Double) {
        // todo brukes denne?
        val context = LocalContext.current

        // mapbox map
        MapboxMap(
            modifier = Modifier.fillMaxSize(),
            style = {
                GenericStyle(
                    // this is the custom style for the map created in mapbox studio on Gabriel's user
                    style = "mapbox://styles/gabricd/cma491e7q002v01slhuhacgnn",
                    // interaction logic for when a polygon is clicked
                    styleState = rememberStyleState {
                        styleInteractionsState.onLayerClicked(
                            id = "fargelagt-v0-wgs84-del-1-spli-6617ya"
                        ) { fsFeature: FeaturesetFeature<FeatureState>, _ ->


                            // 1) Get JSONObject with roof properties
                            val props = fsFeature.properties
                            // 2) Creating a roof object based on properties
                            val roof: Roof = makeRoofFromProps(props)



                            //  TODO remove toast later
                            Toast.makeText(
                                context,
                                "FID=$roof.fid, Egnethet=$roof.egnethet, Helning=${"%.1f".format(roof.helningMean)}°",
                                Toast.LENGTH_LONG
                            ).show()



                            true  // indikerer at du har konsumert klikket
                        }
                    }
                )
            },
            mapViewportState = rememberMapViewportState {
                setCameraOptions {
                    // sets the zoom for the map
                    zoom(13.0)
                    // takes the map to the cordinates
                    center(Point.fromLngLat(long, lat))
                    pitch(0.0)
                    bearing(0.0)
                }
            }
        )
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

