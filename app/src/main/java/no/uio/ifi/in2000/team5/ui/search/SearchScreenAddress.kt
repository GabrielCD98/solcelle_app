package no.uio.ifi.in2000.team5.ui.search

import android.annotation.SuppressLint
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.mapbox.search.autofill.AddressAutofillSuggestion
import no.uio.ifi.in2000.team5.R
import no.uio.ifi.in2000.team5.ui.guide.GuideScreen

// This file is used to display the search screen in the app
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun SearchScreenAddress(
    navController: NavHostController,
    viewModel: SearchViewModel = viewModel()
) {

    val selectedPlace = viewModel.selectedPlace2
    // tells if the "Finn bolig"-button should be enabled or not
    val isEnabled = selectedPlace != null
    val context = LocalContext.current
    // for hiding the keyboard
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    // query is the text in the search bar and used to get suggestions
    val query by viewModel.query.collectAsState()

    val boxBaseColor = Black

    // Control whether guide is showing
    var showGuide by rememberSaveable { mutableStateOf(false) }

    // Exit guide handler
    val handleGuideFinish = { showGuide = false }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        BackgroundImage() // sets background image

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            val availableHeight = maxHeight //
            val searchBarHeight = 56.dp

            // Info icon to open guide
            InfoButton(
                onClick = {
                    Log.d("SearchScreen", "Info tapped")
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    showGuide = true
                },
                modifier = Modifier
                    .align(Alignment.Center)
                    .statusBarsPadding()
                    .padding(8.dp)
            )

            // Search bar
            AddressSearchTextField(
                query = query,
                onQueryChange = {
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


            // find home button that takes you to next screen when a address is selected
            FindHomeButton(
                onClick = {

                    // error message if no address is selected
                    if (!isEnabled) {
                        Toast.makeText(context, "Ingen adresse valgt", Toast.LENGTH_SHORT).show()
                        return@FindHomeButton
                    } else {
                        viewModel.selectedPlace2?.let { loc ->
                            val cityEncoded = Uri.encode(loc.city)
                            navController.navigate("map/${loc.latitude}/${loc.longitude}/$cityEncoded")
                        }
                        viewModel.resetSearchVM()
                    }
                },
                enabled = isEnabled,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = searchBarHeight + 16.dp)
                    .widthIn(min = 200.dp, max = 300.dp),
                baseColor = boxBaseColor
            )

            // Suggested addresses list
            AddressSuggestionsList(
                suggestions = viewModel.suggestions,
                baseColor = boxBaseColor,
                onSuggestionClick = { suggestion ->
                    // hides keyboard when a suggestion is selected
                    focusManager.clearFocus()
                    keyboardController?.hide()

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
            // button to show profiles
            ShowHomesButton(
                onClick = { navController.navigate("profilesList") },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth(),
                baseColor = boxBaseColor
            )

            // Overlay the GuideScreen when toggled


            if (showGuide) {
                // Show the guide screen
                GuideScreen(onFinish = handleGuideFinish)
            }
        }

    }
}

// Item for address suggestions
@Composable
fun SuggestionAddressItem(
    suggestion: AddressAutofillSuggestion,
    baseColor: Color = Color(0xFF010634),
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 0.5.dp) // Minimized spacing between items
            .background(
                color = baseColor.copy(alpha = 1f),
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

// Background image for the search screen
@Composable
fun BackgroundImage() {
    Image(
        painter = painterResource(id = R.drawable.background_search_address),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
}

// textfield for searching for addresses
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
            focusedContainerColor = baseColor.copy(alpha = 0.8f),
            unfocusedContainerColor = baseColor.copy(alpha = 0.8f),
            cursorColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
        placeholder = {
            Text(placeholderText, color = Color.LightGray, fontSize = 16.sp)
        },
        singleLine = true
    )
}

// find home button that takes you to next screen
// wont click if no address is selected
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
            containerColor = baseColor.copy(alpha = if (enabled) 0.8f else 0.5f), //
            contentColor = Color.White
        )
    ) {
        Text(text)
    }
}

// list of SuggestionAddressItem
@Composable
fun AddressSuggestionsList(
    suggestions: List<AddressAutofillSuggestion>,
    onSuggestionClick: (AddressAutofillSuggestion) -> Unit,
    modifier: Modifier = Modifier,
    maxItems: Int = 4,
    baseColor: Color = Color(0xFF010634),
    suggestionOffset: Dp = 20.dp
) {
    if (suggestions.isEmpty()) return

    LazyColumn(
        modifier = modifier
            .offset(y = suggestionOffset)
    ) {
        items(suggestions.take(maxItems)) { suggestion ->
            SuggestionAddressItem(suggestion, baseColor = baseColor) {
                onSuggestionClick(suggestion)
            }
        }
    }
}

// Button that takes you to the profile list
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
            contentColor = Color.White
        )
    ) {
        Text(text)
    }
}

// Info button
@Composable
fun InfoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = Color.White,
    background: Color = Black,
    size: Dp = 56.dp,
    padding: Dp = 8.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick)
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Show guide",
            tint = iconTint,
        )
    }
}

