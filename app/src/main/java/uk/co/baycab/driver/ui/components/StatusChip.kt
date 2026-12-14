package uk.co.baycab.driver.ui.components

import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.ui.theme.BaySuccess

@Composable
fun TripStatusChip(status: TripStatus, modifier: Modifier = Modifier) {
    val colors = when (status) {
        TripStatus.Completed -> AssistChipDefaults.assistChipColors(
            containerColor = BaySuccess.copy(alpha = 0.2f),
            labelColor = BaySuccess,
        )
        TripStatus.Cancelled -> AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            labelColor = MaterialTheme.colorScheme.onErrorContainer,
        )
        else -> AssistChipDefaults.assistChipColors()
    }
    AssistChip(
        onClick = {},
        enabled = false,
        modifier = modifier,
        label = { Text(status.driverLabel) },
        colors = colors,
    )
}