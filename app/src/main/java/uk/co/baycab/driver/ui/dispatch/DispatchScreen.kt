package uk.co.baycab.driver.ui.dispatch

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.co.baycab.driver.data.model.TripDto
import uk.co.baycab.driver.domain.PlaceSummary
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.domain.formatPence
import uk.co.baycab.driver.ui.components.ErrorBanner
import uk.co.baycab.driver.ui.components.TripStatusChip

@Composable
fun DispatchScreen(
    viewModel: DispatchViewModel,
    onOpenTrip: (Long) -> Unit,
    onLogout: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isOnline) {
        if (state.isOnline) viewModel.refresh()
    }

    if (state.loading) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = state.userName?.let { "Hi, $it" } ?: "Driver",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = if (state.isOnline) "You are online" else "You are offline",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            IconButton(onClick = { viewModel.refresh() }, enabled = !state.refreshing) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Refresh")
            }
            IconButton(onClick = onLogout) {
                Icon(Icons.Outlined.Logout, contentDescription = "Sign out")
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Go online", style = MaterialTheme.typography.titleMedium)
            if (state.togglingOnline) {
                CircularProgressIndicator(Modifier.height(24.dp), strokeWidth = 2.dp)
            } else {
                Switch(checked = state.isOnline, onCheckedChange = { viewModel.toggleOnline() })
            }
        }

        ErrorBanner(state.error, Modifier.fillMaxWidth())

        if (state.refreshing) {
            LinearRefreshingHint()
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.isOnline) {
                item { SectionTitle("Active job") }
                if (state.activeTrips.isEmpty()) {
                    item { EmptyHint("No active trip. New offers appear below.") }
                } else {
                    items(state.activeTrips, key = { it.id }) { trip ->
                        TripCard(trip, onClick = { onOpenTrip(trip.id) })
                    }
                }
                item { SectionTitle("Offers") }
                if (state.offers.isEmpty()) {
                    item { EmptyHint("No open offers right now.") }
                } else {
                    items(state.offers, key = { it.id }) { trip ->
                        TripCard(trip, onClick = { onOpenTrip(trip.id) })
                    }
                }
            } else {
                item {
                    EmptyHint("Go online to receive trip offers and manage your active job.")
                }
            }

            if (state.recentTrips.isNotEmpty()) {
                item { SectionTitle("Recent") }
                items(state.recentTrips, key = { it.id }) { trip ->
                    TripCard(trip, onClick = { onOpenTrip(trip.id) })
                }
            }
        }
    }
}

@Composable
private fun LinearRefreshingHint() {
    Text(
        "Refreshing…",
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.padding(bottom = 4.dp),
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun EmptyHint(text: String) {
    Card(Modifier.fillMaxWidth()) {
        Text(
            text,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun TripCard(trip: TripDto, onClick: () -> Unit) {
    val status = TripStatus.from(trip.status)
    val pickup = PlaceSummary.from(
        trip.pickup?.address,
        trip.pickup?.postcode,
        trip.pickup?.lat,
        trip.pickup?.lng,
    )
    val dropoff = PlaceSummary.from(
        trip.dropoff?.address,
        trip.dropoff?.postcode,
        trip.dropoff?.lat,
        trip.dropoff?.lng,
    )
    Card(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Trip #${trip.id}", style = MaterialTheme.typography.titleMedium)
                TripStatusChip(status)
            }
            Text("Pickup: ${pickup.line}", style = MaterialTheme.typography.bodyMedium)
            Text("Drop-off: ${dropoff.line}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Est. ${formatPence(trip.estimatedFarePence)}",
                style = MaterialTheme.typography.labelLarge,
            )
            TextButton(onClick = onClick) { Text("Open") }
        }
    }
}