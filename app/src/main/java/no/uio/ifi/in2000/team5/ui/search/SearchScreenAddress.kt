package no.uio.ifi.in2000.team5.ui.search


import android.annotation.SuppressLint
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button

import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.mapbox.search.autofill.AddressAutofillSuggestion
import no.uio.ifi.in2000.team5.R
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp



// todo refactor?
//@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreenAddress(
    navController: NavHostController,
    viewModel: SearchViewModel = viewModel(),
    frostModel: FrostViewModel
) {
    // for toast function
    val selectedPlace = viewModel.selectedPlace2
    val isEnabled = selectedPlace != null
    val context = LocalContext.current

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager      = LocalFocusManager.current
    var query by remember { mutableStateOf("") }
    // Definer fargen én gang for gjenbruk:
    val boxBaseColor = Color(0xFF010634)

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.background_search_address),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            val availableHeight = maxHeight
            val searchBarHeight = 56.dp

            // 1) Søke­feltet med #010634
            TextField(
                value = query,
                onValueChange = {
                    query = it
                    frostModel.setLoc(it)
                    viewModel.onQueryChange(it)
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .widthIn(max = 500.dp)
                    .fillMaxWidth(0.8f)
                    .height(searchBarHeight),
                shape = RoundedCornerShape(8.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor   = Color(0xFF010634).copy(alpha = 0.8f),
                    unfocusedContainerColor = Color(0xFF010634).copy(alpha = 0.8f),
                    cursorColor = Color.White,

                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,

                ),
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                placeholder = {
                    Text("Skriv inn adresse", color = Color.LightGray, fontSize = 16.sp)
                },
                singleLine = true
            )

            // 2) "Finn hus/bolig"-knappen med #010634
            Button(

                onClick = {
                    if (!isEnabled) {
                        Toast.makeText(context, "Ingen adresse valgt", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    viewModel.selectedPlace2?.let { loc ->
                        val cityEncoded = Uri.encode(loc.city)

                        navController.navigate("map/${loc.latitude}/${loc.longitude}/$cityEncoded")
//                        navController.navigate("map")
//                            navController.navigate("map/${loc.latitude}/${loc.longitude}/")
                    }
                    viewModel.resetSearchVM()
                },
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = searchBarHeight + 16.dp)
                    .widthIn(min = 200.dp, max = 300.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = boxBaseColor.copy(alpha = 0.8f),
                    contentColor   = Color.White
                )
            ) {
                Text("Finn bolig")
            }

            // 3) Forslagslisten med #010634
            if (viewModel.suggestions.isNotEmpty()) {
                val suggestionOffset = 20.dp
                LazyColumn(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = searchBarHeight - 16.dp)
                        .offset(y = suggestionOffset)   // ← here!
                        .widthIn(max = 500.dp)
                        .fillMaxWidth(0.8f)
                        .heightIn(max = availableHeight - suggestionOffset - 16.dp)
                ) {
                    // shows the 4 most related suggestions
                    items(viewModel.suggestions.take(4)) { suggestion ->
                        // FIXED: Removed outer box and just using SuggestionAddressItem with minimal spacing
                        SuggestionAddressItem(suggestion) {
                            // 1) clear focus so the TextField is no longer "active"
                            focusManager.clearFocus()
                            // 2) tell the keyboard to hide
                            keyboardController?.hide()
                            query = suggestion.name
                            viewModel.onSuggestionSelect(suggestion)
                        }
                    }
                }
            }

            // 4) Profil-knappen nederst med #010634
            Button(
                onClick = { navController.navigate("profilesList") },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()          // ← ensure safe distance from nav bar
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = boxBaseColor.copy(alpha = 0.8f),
                    contentColor   = Color.White
                )
            ) {
                Text("Vis mine hjem")
            }
        }
    }
}


@Composable
fun SuggestionAddressItem(
    suggestion: AddressAutofillSuggestion,
    onClick: () -> Unit
) {
    // Samme base-farge som resten
    val boxBaseColor = Color(0xFF010634)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 0.5.dp) // Minimized spacing between items
            .background(
                color = boxBaseColor.copy(alpha = 1f),
                shape = RoundedCornerShape(2.dp) // Reduced corner radius
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column {
            Text(
                text = suggestion.name,
                fontSize = 16.sp,
                color = Color.White,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = suggestion.formattedAddress,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1
            )

        }
    }
}


