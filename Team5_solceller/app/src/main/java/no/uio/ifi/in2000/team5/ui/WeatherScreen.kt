package no.uio.ifi.in2000.team5.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.Text
import androidx.compose.foundation.lazy.items

@Composable
fun WeatherScreen(model:FrostViewModel) {
    val data by model.weatherList.collectAsState()
    if(data==null){
        Box {
            Text("COULDNT FIND SHIT")}
        } else{
            Column{
                Text(data.toString())
            }

    }


}






