package uk.co.baycab.driver.ui.trip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Navigation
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.domain.formatPence
import uk.co.baycab.driver.domain.openExternalNavigation
import uk.co.baycab.driver.ui.components.ErrorBanner
import uk.co.baycab.driver.ui.components.TripStatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    viewModel: TripDetailViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.trip?.let { "Trip #${it.id}" } ?: "Trip") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        if (state.loading && state.trip == null) {
            Column(
                Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ErrorBanner(state.error, Modifier.fillMaxWidth())
            state.trip?.let { trip ->
                TripStatusChip(state.status)
                Text("Pickup", style = MaterialTheme.typography.labelLarge)
                Text(state.pickup?.line ?: "—", style = MaterialTheme.typography.bodyLarge)
                NavigateRow("Navigate to pickup", state.pickup) { lat, lng, label ->
                    openExternalNavigation(context, lat, lng, label)
                }
                Spacer(Modifier.height(4.dp))
                Text("Drop-off", style = MaterialTheme.typography.labelLarge)
                Text(state.dropoff?.line ?: "—", style = MaterialTheme.typography.bodyLarge)
                NavigateRow("Navigate to drop-off", state.dropoff) { lat, lng, label ->
                    openExternalNavigation(context, lat, lng, label)
                }
                Text(
                    "Fare est. ${formatPence(trip.estimatedFarePence)}",
                    style = MaterialTheme.typography.titleMedium,
                )

                ActionSection(
                    state = state,
                    onAccept = viewModel::accept,
                    onDecline = viewModel::decline,
                    onAdvance = viewModel::advanceStatus,
                )
            } ?: Text("Trip not found.", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun NavigateRow(
    label: String,
    place: uk.co.baycab.driver.domain.PlaceSummary?,
    onNavigate: (Double, Double, String?) -> Unit,
) {
    OutlinedButton(
        onClick = {
            val p = place
            if (p != null && p.hasCoordinates) {
                onNavigate(p.lat!!, p.lng!!, p.line)
            }
        },
        enabled = place?.hasCoordinates == true,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(Icons.Outlined.Navigation, contentDescription = null)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun ActionSection(
    state: TripDetailUiState,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onAdvance: () -> Unit,
) {
    if (state.acting) {
        CircularProgressIndicator()
        return
    }
    when {
        state.isOffer -> {
            Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) { Text("Accept") }
        }
        state.canDecline -> {
            OutlinedButton(onClick = onDecline, modifier = Modifier.fillMaxWidth()) { Text("Decline assignment") }
        }
        state.actionLabel != null && state.status != TripStatus.Completed && state.status != TripStatus.Cancelled -> {
            Button(onClick = onAdvance, modifier = Modifier.fillMaxWidth()) {
                Text(state.actionLabel!!)
            }
        }
        state.status.isTerminal -> {
            Text("This trip is ${state.status.driverLabel.lowercase()}.")
        }
    }
}