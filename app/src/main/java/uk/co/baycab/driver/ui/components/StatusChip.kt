package uk.co.baycab.driver.ui.components

import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.domain.tripStatusLabelRes

@Composable
fun TripStatusChip(status: TripStatus, modifier: Modifier = Modifier) {
    val label = stringResource(tripStatusLabelRes(status))
    val colors = when (status) {
        TripStatus.Completed -> AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        )
        TripStatus.Cancelled -> AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        )
        TripStatus.InProgress, TripStatus.EnRoute -> AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        )
        else -> AssistChipDefaults.assistChipColors()
    }
    AssistChip(
        onClick = {},
        modifier = modifier.semantics { contentDescription = label },
        enabled = false,
        label = { Text(label) },
        colors = colors,
    )
}