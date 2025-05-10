package no.uio.ifi.in2000.team5.ui.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.mapbox.search.autofill.AddressAutofillSuggestion
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel

@Composable
fun SearchScreenAddress(navController: NavHostController, viewModel: SearchViewModel = viewModel(),frostModel: FrostViewModel) {

                    // todo if time pass this to the viewmodel
                    var query by rememberSaveable { mutableStateOf("") }
    val lifecycleOwner = LocalLifecycleOwner.current

    // resets state when navigating away from the screen
    DisposableEffect(lifecycleOwner) {
        onDispose {
            // Dette kjører når du navigerer vekk
            query = ""

        }
    }

                    // Use BoxWithConstraints to get the total available height
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        val availableHeight = maxHeight
                        val searchBarHeight = 56.dp // Approximate height of TextField

                        // The search bar is always exactly in the center
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .widthIn(max = 500.dp)
                                .fillMaxWidth(0.8f)
                                .height(searchBarHeight)
                        ) {
                            TextField(
                                value = query,
                onValueChange = {
                    query = it
                    frostModel.setLoc(it)
                    viewModel.onQueryChange(it)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search places") },
                singleLine = true
            )
        }

        // Suggestions appear below the search bar
        if (viewModel.suggestions.isNotEmpty()) {
            val topPadding = (availableHeight / 2) + (searchBarHeight / 2) + 8.dp

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth(0.8f)
                    .align(Alignment.TopCenter)
                    .padding(top = topPadding)
                    .heightIn(max = availableHeight - topPadding - 16.dp) // Leave space at bottom
            ) {
                items(viewModel.suggestions) { suggestion ->
                    SuggestionAddressItem(suggestion) {
                        query = suggestion.name
                        viewModel.onSuggestionSelect(suggestion)
                    }
                }
            }
        }

        // Selected place shown if available
        viewModel.selectedPlace2?.let {
            Spacer(modifier = Modifier.height(16.dp))
            Text("${it.addressName} ${it.latitude} ${it.longitude} ${it.city} ${it.postalCode} ")
        }
      ///Should not be here
      Button(onClick = {
        navController.navigate("homeProfileScreen")
    }
) {Text("Vær og beregninger")}
        // "Til planlegging" button at the bottom of the screen
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        ) {
            Button(
                onClick = {
                    viewModel.selectedPlace2?.let { loc ->
                        navController.navigate("map/${loc.latitude}/${loc.longitude}")
                    }
                },
                modifier = Modifier
                    .widthIn(min = 200.dp, max = 300.dp)
            ) {
                Text("Til planlegging")
            }
        }
    }
}

@Composable
fun SuggestionAddressItem(
    suggestion: AddressAutofillSuggestion,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = suggestion.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = suggestion.formattedAddress,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1
            )
        }
    }
}

