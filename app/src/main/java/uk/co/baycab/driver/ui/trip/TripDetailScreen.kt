package uk.co.baycab.driver.ui.trip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.co.baycab.driver.R
import uk.co.baycab.driver.domain.PlaceSummary
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.domain.formatPence
import uk.co.baycab.driver.domain.openExternalNavigation
import uk.co.baycab.driver.domain.tripStatusLabelRes
import uk.co.baycab.driver.ui.components.ErrorBanner
import uk.co.baycab.driver.ui.components.TripStatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    viewModel: TripDetailViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        state.trip?.let { stringResource(R.string.trip_reference, it.id) }
                            ?: stringResource(R.string.trip_title),
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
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
                Text(
                    stringResource(R.string.label_pickup),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.semantics { heading() },
                )
                Text(state.pickup?.line ?: "—", style = MaterialTheme.typography.bodyLarge)
                NavigateRow(state.pickup)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.label_dropoff),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.semantics { heading() },
                )
                Text(state.dropoff?.line ?: "—", style = MaterialTheme.typography.bodyLarge)
                NavigateRow(state.dropoff)
                Text(
                    "${stringResource(R.string.offer_fare)} ${formatPence(trip.estimatedFarePence)}",
                    style = MaterialTheme.typography.titleMedium,
                )

                ActionSection(
                    state = state,
                    onAccept = viewModel::accept,
                    onDecline = viewModel::decline,
                    onAdvance = viewModel::advanceStatus,
                )
            } ?: Text(
                stringResource(R.string.error_generic_title),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun NavigateRow(place: PlaceSummary?) {
    val context = LocalContext.current
    val mapsLabel = stringResource(R.string.action_open_maps)
    OutlinedButton(
        onClick = {
            val p = place
            if (p != null && p.hasCoordinates) {
                openExternalNavigation(context, p.lat!!, p.lng!!, p.line)
            }
        },
        enabled = place?.hasCoordinates == true,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
    ) {
        Icon(Icons.Outlined.Navigation, contentDescription = null)
        Text(mapsLabel, modifier = Modifier.padding(start = 8.dp))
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
            Button(
                onClick = onAccept,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) {
                Text(stringResource(R.string.action_accept))
            }
        }
        state.canDecline && state.canAdvance -> {
            Button(
                onClick = onAdvance,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) {
                Text(stringResource(state.actionLabelRes!!))
            }
            OutlinedButton(
                onClick = onDecline,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_decline))
            }
        }
        state.canDecline -> {
            OutlinedButton(
                onClick = onDecline,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_decline))
            }
        }
        state.canAdvance -> {
            Button(
                onClick = onAdvance,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) {
                Text(stringResource(state.actionLabelRes!!))
            }
        }
        state.status.isTerminal -> {
            val message = when (state.status) {
                TripStatus.Completed -> stringResource(R.string.trip_terminal_complete)
                TripStatus.Cancelled -> stringResource(R.string.trip_terminal_cancelled)
                else -> stringResource(tripStatusLabelRes(state.status))
            }
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}