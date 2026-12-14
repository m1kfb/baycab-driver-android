package uk.co.baycab.driver.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uk.co.baycab.driver.data.model.TripDto
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.domain.formatPence
import uk.co.baycab.driver.ui.components.DebugEnvBanner
import uk.co.baycab.driver.ui.components.ErrorBanner
import uk.co.baycab.driver.ui.components.TripStatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onToggleOnline: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onOpenTrip: (Long) -> Unit,
    onAcceptTrip: (TripDto) -> Unit,
    onLifecycleVisible: () -> Unit,
    onLifecycleHidden: () -> Unit,
) {
    DisposableEffect(Unit) {
        onLifecycleVisible()
        onDispose { onLifecycleHidden() }
    }

    Scaffold(
        topBar = {
            Column {
                DebugEnvBanner()
                TopAppBar(
                    title = { Text("Hello, ${state.driverName.ifBlank { "driver" }}") },
                    actions = {
                        IconButton(onClick = onRefresh, enabled = !state.isRefreshing) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                        }
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out")
                        }
                    },
                )
            }
        },
    ) { padding ->
        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(8.dp))
                    Text("Loading jobs…")
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        OnlineCard(
                            isOnline = state.isOnline,
                            isToggling = state.isTogglingOnline,
                            onToggle = onToggleOnline,
                        )
                    }
                    state.error?.let { message ->
                        item { ErrorBanner(message) }
                    }
                    state.buckets.activeTrip?.let { trip ->
                        item {
                            Text("Active trip", style = MaterialTheme.typography.titleMedium)
                        }
                        item {
                            TripCard(trip = trip, onClick = { onOpenTrip(trip.id) })
                        }
                    }
                    if (state.isOnline) {
                        item {
                            Text("Available jobs", style = MaterialTheme.typography.titleMedium)
                        }
                        if (state.buckets.offers.isEmpty() && state.buckets.activeTrip == null) {
                            item {
                                Text(
                                    "No open jobs right now. Pull to refresh or wait for new requests.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        items(state.buckets.offers, key = { it.id }) { trip ->
                            OfferCard(
                                trip = trip,
                                onAccept = { onAcceptTrip(trip) },
                                onOpen = { onOpenTrip(trip.id) },
                            )
                        }
                    } else if (state.buckets.activeTrip == null) {
                        item {
                            Text(
                                "Go online to receive trip offers.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineCard(
    isOnline: Boolean,
    isToggling: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(if (isOnline) "You are online" else "You are offline", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (isOnline) "Receiving trip offers" else "Not receiving offers",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (isToggling) {
                CircularProgressIndicator()
            } else {
                Switch(checked = isOnline, onCheckedChange = onToggle)
            }
        }
    }
}

@Composable
private fun TripCard(trip: TripDto, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        TripSummary(trip)
    }
}

@Composable
private fun OfferCard(trip: TripDto, onAccept: () -> Unit, onOpen: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TripSummary(trip)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onAccept) { Text("Accept") }
                Button(onClick = onOpen) { Text("Details") }
            }
        }
    }
}

@Composable
private fun TripSummary(trip: TripDto) {
    val status = TripStatus.from(trip.status)
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Trip #${trip.id}", style = MaterialTheme.typography.titleMedium)
            TripStatusChip(status)
        }
        Text("Pickup: ${trip.pickup?.address ?: trip.pickup?.postcode ?: "—"}")
        Text("Drop-off: ${trip.dropoff?.address ?: trip.dropoff?.postcode ?: "—"}")
        Text("Est. fare: ${formatPence(trip.estimatedFarePence)}")
    }
}