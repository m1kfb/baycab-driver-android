package uk.co.baycab.driver.ui.trip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import uk.co.baycab.driver.domain.DriverTripDetailActions
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.domain.formatPence
import uk.co.baycab.driver.ui.components.ErrorBanner
import uk.co.baycab.driver.ui.components.TripStatusChip
import uk.co.baycab.driver.ui.util.openExternalNavigation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    state: TripDetailUiState,
    currentDriverProfileId: Long?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onAdvanceStatus: () -> Unit,
) {
    val context = LocalContext.current
    val trip = state.trip
    val status = TripStatus.from(trip?.status)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(trip?.let { "Trip #${it.id}" } ?: "Trip") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Text("↻")
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoading && trip == null -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                }
            }
            trip == null -> {
                Column(Modifier.padding(padding).padding(16.dp)) {
                    Text("Trip not found.")
                    state.error?.let { ErrorBanner(it) }
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TripStatusChip(status)
                    Text(status.driverLabel, style = MaterialTheme.typography.titleMedium)
                    Text("Estimated fare: ${formatPence(trip.estimatedFarePence)}")
                    PlaceBlock(label = "Pickup", address = trip.pickup?.address, postcode = trip.pickup?.postcode)
                    PlaceBlock(label = "Drop-off", address = trip.dropoff?.address, postcode = trip.dropoff?.postcode)
                    state.error?.let { ErrorBanner(it) }

                    OutlinedButton(
                        onClick = { openExternalNavigation(context, trip.pickup, "Pickup") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = trip.pickup?.lat != null,
                    ) {
                        Text("Navigate to pickup")
                    }
                    OutlinedButton(
                        onClick = { openExternalNavigation(context, trip.dropoff, "Drop-off") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = trip.dropoff?.lat != null,
                    ) {
                        Text("Navigate to drop-off")
                    }

                    if (DriverTripDetailActions.canAcceptOffer(trip)) {
                        Button(onClick = onAccept, modifier = Modifier.fillMaxWidth(), enabled = !state.isWorking) {
                            Text("Accept trip")
                        }
                    }
                    if (DriverTripDetailActions.canDeclineAssignment(trip, currentDriverProfileId)) {
                        OutlinedButton(
                            onClick = onDecline,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isWorking,
                        ) {
                            Text("Decline")
                        }
                    }

                    status.nextActionLabel?.let { label ->
                        Button(
                            onClick = onAdvanceStatus,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isWorking,
                        ) {
                            Text(label)
                        }
                    }

                    if (state.isWorking) {
                        Spacer(Modifier.height(8.dp))
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceBlock(label: String, address: String?, postcode: String?) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(address ?: "—", style = MaterialTheme.typography.bodyLarge)
        postcode?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}