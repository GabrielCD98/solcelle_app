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


    @Composable
    fun MapWithPolygonClick(long: Double, lat: Double) {
        val context = LocalContext.current

        MapboxMap(
            modifier = Modifier.fillMaxSize(),
            style = {
                GenericStyle(
                    style = "mapbox://styles/gabricd/cma491e7q002v01slhuhacgnn",
                    styleState = rememberStyleState {
                        styleInteractionsState.onLayerClicked(
                            id = "fargelagt-v0-wgs84-del-1-spli-6617ya"
                        ) { fsFeature: FeaturesetFeature<FeatureState>, _ ->
                            // 1) Hent JSONObject med alle egenskaper
                            val props = fsFeature.properties

                            // 2) Les ut de feltene du vil ha
                            val fid          = props.optInt("FID")
                            val helningMean  = props.optDouble("helning_mean")
                            val retningMean  = props.optDouble("retning_mean")
                            val area         = props.optDouble("area")
                            val perimeter    = props.optDouble("perimeter")
                            val egnethet     = props.optDouble("Egnethet")

                            // 3) Vis det i en Toast
                            Toast.makeText(
                                context,
                                "FID=$fid, Egnethet=$egnethet, Helning=${"%.1f".format(helningMean)}°",
                                Toast.LENGTH_LONG
                            ).show()

                            true  // indikerer at du har konsumert klikket
                        }
                    }
                )
            },
            mapViewportState = rememberMapViewportState {
                setCameraOptions {
                    zoom(13.0)
                    center(Point.fromLngLat(long, lat))
                    pitch(0.0)
                    bearing(0.0)
                }
            }
        )
    }