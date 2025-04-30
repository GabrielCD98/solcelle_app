package no.uio.ifi.in2000.team5.ui.mapbox

// do not remove unused imports before checking on Markus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mapbox.geojson.Point
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.Style // this is needed if we decide to use the default mapbox styles
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.GenericStyle
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.extension.compose.style.rememberStyleState
import com.mapbox.maps.interactions.FeatureState


// takes in the coordinates of the location to be shown on the map as double values
@OptIn(MapboxExperimental::class)
@Composable
fun MapBoxBasic(long: Double, lat: Double)  {

            MapboxMap(
                Modifier.fillMaxSize(),
//                style = { MapStyle(style = Style.SATELLITE) }, // Style.SATELLITE gives the newest satelite view
//                style = { MapStyle(style = "mapbox://styles/solscellegjengen/cm9e9aylx00hv01sb4rcv83n2") }, // custom style with satelite. Make sure the custom style is set to the same version
                style = { MapStyle(style = "mapbox://styles/gabricd/cma491e7q002v01slhuhacgnn") }, // custom style with satelite. Make sure the custom style is set to the same version


                mapViewportState = rememberMapViewportState {
                    setCameraOptions {
                        zoom(13.0)
                        center(Point.fromLngLat(long, lat))
                        pitch(0.0)
                        bearing(0.0)
                    }
                },
            )


    // ignore this
//    MapboxMap(
//        Modifier.fillMaxSize(),
//        style = {
//            GenericStyle(
//                style = "mapbox://styles/gabricd/cma491e7q002v01slhuhacgnn",
//                styleState = rememberStyleState {
//                    styleInteractionsState.onLayerClicked(id = "fargelagt-v0-wgs84-del-1-spli-6617ya") { featureFeature, _ ->
//                        featureFeature.setFeatureState(
//                            FeatureState {
//                                addBooleanState("state", true)
//                            }
//                        )
//                        return@onLayerClicked true
//                    }
//                }
//            )
//        }
//    )







        }


