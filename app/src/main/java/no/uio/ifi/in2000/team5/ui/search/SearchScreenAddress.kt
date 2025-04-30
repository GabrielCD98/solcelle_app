package no.uio.ifi.in2000.team5.ui.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mapbox.search.autofill.AddressAutofillSuggestion

@Composable
fun SearchScreenAddress(viewModel: SearchViewModel = viewModel()) {
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextField(
            value = query,
            onValueChange = {
                query = it
                viewModel.onQueryChange(it)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search places") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (viewModel.suggestions.isNotEmpty()) {
            LazyColumn {
                items(viewModel.suggestions) { suggestion ->
                    SuggestionAddressItem(suggestion) {
                        viewModel.onSuggestionSelect(suggestion)
                    }
                }
            }
        }

        viewModel.selectedPlace?.let {
            Spacer(modifier = Modifier.height(16.dp))
            Text(it)
        }
    }
}

@Composable
fun SuggestionAddressItem(
    suggestion: AddressAutofillSuggestion,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = suggestion.name,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = suggestion.formattedAddress,
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = onClick) {
                Text("Select")
            }
        }
    }
}
