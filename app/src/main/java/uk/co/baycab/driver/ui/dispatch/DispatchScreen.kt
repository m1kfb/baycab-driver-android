package uk.co.baycab.driver.ui.dispatch

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.co.baycab.driver.R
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
    val onlineTitle = stringResource(R.string.online_title)
    val offlineTitle = stringResource(R.string.offline_title)
    val toggleCd = stringResource(R.string.online_toggle_cd)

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

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .semantics { heading() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = state.userName?.let { stringResource(R.string.hello_name, it) }
                        ?: stringResource(R.string.hello_fallback),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = if (state.isOnline) {
                        stringResource(R.string.online_title)
                    } else {
                        stringResource(R.string.offline_title)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            IconButton(
                onClick = { viewModel.refresh() },
                enabled = !state.refreshing,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.cd_refresh))
            }
            IconButton(
                onClick = onLogout,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = stringResource(R.string.cd_logout))
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.action_go_online), style = MaterialTheme.typography.titleMedium)
            if (state.togglingOnline) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Switch(
                    checked = state.isOnline,
                    onCheckedChange = { viewModel.toggleOnline() },
                    modifier = Modifier.semantics {
                        contentDescription = toggleCd
                        stateDescription = if (state.isOnline) onlineTitle else offlineTitle
                        role = Role.Switch
                    },
                )
            }
        }

        ErrorBanner(state.error, Modifier.fillMaxWidth())

        if (state.refreshing) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .size(20.dp)
                    .align(Alignment.CenterHorizontally),
                strokeWidth = 2.dp,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.isOnline) {
                item { SectionTitle(stringResource(R.string.jobs_active)) }
                if (state.activeTrips.isEmpty()) {
                    item {
                        EmptyHint(
                            stringResource(R.string.jobs_active_empty_title),
                            stringResource(R.string.jobs_active_empty_body),
                        )
                    }
                } else {
                    items(state.activeTrips, key = { it.id }) { trip ->
                        TripCard(trip, onClick = { onOpenTrip(trip.id) })
                    }
                }
                item { SectionTitle(stringResource(R.string.jobs_offers)) }
                if (state.offers.isEmpty()) {
                    item {
                        EmptyHint(
                            stringResource(R.string.jobs_offers_empty_title),
                            stringResource(R.string.jobs_offers_empty_body),
                        )
                    }
                } else {
                    items(state.offers, key = { it.id }) { trip ->
                        TripCard(trip, onClick = { onOpenTrip(trip.id) })
                    }
                }
            } else {
                item {
                    EmptyHint(
                        stringResource(R.string.offline_title),
                        stringResource(R.string.offline_sub),
                    )
                }
            }

            if (state.recentTrips.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.jobs_recent)) }
                items(state.recentTrips, key = { it.id }) { trip ->
                    TripCard(trip, onClick = { onOpenTrip(trip.id) })
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .padding(top = 8.dp)
            .semantics { heading() },
    )
}

@Composable
private fun EmptyHint(title: String, body: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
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
    val tripRef = stringResource(R.string.trip_reference, trip.id)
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
                Text(tripRef, style = MaterialTheme.typography.titleMedium)
                TripStatusChip(status)
            }
            Text(
                stringResource(R.string.label_pickup),
                style = MaterialTheme.typography.labelSmall,
            )
            Text(pickup.line, style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.label_dropoff),
                style = MaterialTheme.typography.labelSmall,
            )
            Text(dropoff.line, style = MaterialTheme.typography.bodyMedium)
            Text(
                "${stringResource(R.string.offer_fare)} ${formatPence(trip.estimatedFarePence)}",
                style = MaterialTheme.typography.labelLarge,
            )
            TextButton(
                onClick = onClick,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_open_trip))
            }
        }
    }
}