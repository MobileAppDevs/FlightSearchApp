package com.ongraph.flightsearch.ui.flights

import android.app.DatePickerDialog
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ongraph.flightsearch.data.model.AirportItemDTO
import com.ongraph.flightsearch.data.model.FlightDTOItem
import com.ongraph.flightsearch.data.model.FlightSearchState
import com.ongraph.flightsearch.utils.UtilityMethods.Companion.convertStringToTime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightScreen(viewModel: FlightViewModel = hiltViewModel()) {

    val uiState by viewModel.uiState.collectAsState()
    val airports by viewModel.airports.collectAsState()
    val selectedOrigin by viewModel.selectedOrigin.collectAsState()
    val selectedDestination by viewModel.selectedDestination.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Flight Search") })
        }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // 1. Search Filter Inputs
            SearchInputs(
                airports = airports,
                selectedOrigin = selectedOrigin,
                onOriginSelected = { airport ->
                    viewModel.onEvent(SearchScreenEvent.OriginSelected(airport))
                },
                selectedDestination = selectedDestination,
                onDestinationSelected = { airport ->
                    viewModel.onEvent(SearchScreenEvent.DestinationSelected(airport))
                },
                selectedDate = selectedDate,
                onDateSelected = { selectedDate ->
                    viewModel.onEvent(
                        SearchScreenEvent.DateChanged(
                            selectedDate
                        )
                    )
                }, // Placeholder for a real DatePicker logic
                onSearchClicked = viewModel::searchFlights,
                isLoading = uiState.isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Results Display
            SearchResults(uiState = uiState)
        }
    }
}


//Views used in Screen
@Composable
fun SearchInputs(
    airports: List<AirportItemDTO>?,
    selectedOrigin: AirportItemDTO?,
    onOriginSelected: (AirportItemDTO) -> Unit,
    selectedDestination: AirportItemDTO?,
    onDestinationSelected: (AirportItemDTO) -> Unit,
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    onSearchClicked: () -> Unit,
    isLoading: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        // Origin Dropdown
        AirportDropdown(
            label = "Origin Airport",
            airports = airports,
            selectedAirport = selectedOrigin,
            onAirportSelected = onOriginSelected
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Destination Dropdown
        AirportDropdown(
            label = "Destination Airport",
            airports = airports,
            selectedAirport = selectedDestination,
            onAirportSelected = onDestinationSelected,
            enabled = selectedOrigin != null // Destination enabled only after Origin is selected
        )
        Spacer(modifier = Modifier.height(16.dp))

        DatePickerField(
            selectedDate = selectedDate, onDateSelected = onDateSelected
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Search Button
        Button(
            onClick = onSearchClicked,
            enabled = selectedOrigin != null && selectedDestination != null && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "Search flights"
                    if (!(selectedOrigin != null && selectedDestination != null && !isLoading)) {
                        disabled()
                    }
                }
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Search Flights")
            }
        }
    }
}


@Composable
fun DatePickerField(
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectedCalendar = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                onDateSelected(formatter.format(selectedCalendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis()
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedDate,
            onValueChange = {},
            readOnly = true,
            label = { Text("Flight Date") },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Select Flight Date"
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "Flight date, currently set to $selectedDate"
                }
        )

        // Transparent clickable overlay
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { datePickerDialog.show() })
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AirportDropdown(
    label: String,
    airports: List<AirportItemDTO>?,
    selectedAirport: AirportItemDTO?,
    onAirportSelected: (AirportItemDTO) -> Unit,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription =
                    "$label, currently set to ${selectedAirport?.name ?: "not selected"}"
            } // A
    ) {
        OutlinedTextField(
            value = selectedAirport?.name ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
            enabled = enabled,
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded, onDismissRequest = { expanded = false }) {
            airports?.forEach { airport ->
                DropdownMenuItem(
                    text = {
                        Text("${airport.code} - ${airport.name}")
                    }, onClick = {
                        onAirportSelected(airport)
                        expanded = false
                    },
                    modifier = Modifier.semantics {
                        contentDescription = "Select airport ${airport.name} (${airport.code})"
                    })
            }
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SearchResults(uiState: FlightSearchState) {
    when {
        uiState.isLoading -> {
            // Show loading state below the search form
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                CircularProgressIndicator()
            }
        }

        uiState.error != null -> {
            Text(
                text = uiState.error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
        }

        uiState.flights.isNotEmpty() -> {
            LazyColumn(contentPadding = PaddingValues(top = 8.dp)) {
                item {
                    Text(
                        text = "Found ${uiState.flights.size} Flights",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                items(uiState.flights) { flight ->
                    FlightCard(flight = flight)
                    Divider()
                }
            }
        }

        else -> {
            // Initial state or no results after successful search
            Text(
                text = "Enter your journey details to search for flights.",
                modifier = Modifier.padding(top = 16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FlightCard(flight: FlightDTOItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .semantics {
                contentDescription =
                    "Flight ${flight.flightID}, departs at ${flight.departureTime}, " +
                            "arrives at ${flight.arrivalTime}, price ${flight.price} dollars"
            }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Flight Number: ${flight.flightID} ",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Price: ${flight.price}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Departure and Arrival Times
            Column(
                modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Departure Time: ${(flight.departureTime)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Arrival Time: ${(flight.arrivalTime)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}