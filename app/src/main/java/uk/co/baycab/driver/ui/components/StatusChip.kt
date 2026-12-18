package uk.co.baycab.driver.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.domain.tripStatusLabelRes

@Composable
fun TripStatusChip(status: TripStatus, modifier: Modifier = Modifier) {
    val label = stringResource(tripStatusLabelRes(status))
    val containerColor = when (status) {
        TripStatus.Completed -> MaterialTheme.colorScheme.secondaryContainer
        TripStatus.Cancelled -> MaterialTheme.colorScheme.errorContainer
        TripStatus.InProgress, TripStatus.EnRoute -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val labelColor = when (status) {
        TripStatus.Completed -> MaterialTheme.colorScheme.onSecondaryContainer
        TripStatus.Cancelled -> MaterialTheme.colorScheme.onErrorContainer
        TripStatus.InProgress, TripStatus.EnRoute -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val shape = AssistChipDefaults.shape
    Surface(
        modifier = modifier.semantics { contentDescription = label },
        shape = shape,
        color = containerColor,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = labelColor,
        )
    }
}