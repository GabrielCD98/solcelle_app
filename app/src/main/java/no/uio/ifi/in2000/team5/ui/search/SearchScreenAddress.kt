package no.uio.ifi.in2000.team5.ui.search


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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp



// todo refactor?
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
        BackgroundImage()

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            val availableHeight = maxHeight
            val searchBarHeight = 56.dp

            AddressSearchTextField(
                query = query,
                onQueryChange = {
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
                baseColor = boxBaseColor
            )

            // 2) "Finn hus/bolig"-knappen med #010634
            FindHomeButton(
                onClick = {
                    if (!isEnabled) {
                        Toast.makeText(context, "Ingen adresse valgt", Toast.LENGTH_SHORT).show()
                        return@FindHomeButton
                    }
                    viewModel.selectedPlace2?.let { loc ->
                        navController.navigate("map/${loc.latitude}/${loc.longitude}")
                    }
                    viewModel.resetSearchVM()
                },
                enabled = isEnabled,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = searchBarHeight + 16.dp)
                    .widthIn(min = 200.dp, max = 300.dp),
                baseColor = boxBaseColor
            )

            // 3) Suggested addresses
            AddressSuggestionsList(
                suggestions = viewModel.suggestions,
                onSuggestionClick = { suggestion ->
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    query = suggestion.name
                    viewModel.onSuggestionSelect(suggestion)
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = searchBarHeight - 16.dp)
                    .widthIn(max = 500.dp)
                    .fillMaxWidth(0.8f)
                    .heightIn(max = availableHeight - 36.dp)
            )
            // 4) Profil-knappen nederst med #010634
            ShowHomesButton(
                onClick = { navController.navigate("profilesList") },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth(),
                baseColor = boxBaseColor
            )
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


@Composable
fun BackgroundImage() {
    Image(
        painter = painterResource(id = R.drawable.background_search_address),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
}

// in SearchComponents.kt (or wherever you like)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressSearchTextField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    baseColor: Color = Color(0xFF010634),
    placeholderText: String = "Skriv inn adresse"
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor   = baseColor.copy(alpha = 0.8f),
            unfocusedContainerColor = baseColor.copy(alpha = 0.8f),
            cursorColor             = Color.White,
            focusedIndicatorColor   = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
        placeholder = {
            Text(placeholderText, color = Color.LightGray, fontSize = 16.sp)
        },
        singleLine = true
    )
}


@Composable
fun FindHomeButton(
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    baseColor: Color = Color(0xFF010634),
    text: String = "Finn bolig"
) {
    Button(
        onClick = onClick,

        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
             containerColor = baseColor.copy(alpha = if(enabled) 0.8f else 0.5f),
            contentColor   = Color.White
        )
    ) {
        Text(text)
    }
}


@Composable
fun AddressSuggestionsList(
    suggestions: List<AddressAutofillSuggestion>,
    onSuggestionClick: (AddressAutofillSuggestion) -> Unit,
    modifier: Modifier = Modifier,
    maxItems: Int = 4,
    suggestionOffset: Dp = 20.dp
) {
    if (suggestions.isEmpty()) return

    LazyColumn(
        modifier = modifier
            .offset(y = suggestionOffset)
    ) {
        items(suggestions.take(maxItems)) { suggestion ->
            SuggestionAddressItem(suggestion) {
                onSuggestionClick(suggestion)
            }
        }
    }
}

@Composable
fun ShowHomesButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    baseColor: Color = Color(0xFF010634),
    text: String = "Vis mine hjem"
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = baseColor.copy(alpha = 0.8f),
            contentColor   = Color.White
        )
    ) {
        Text(text)
    }
}

