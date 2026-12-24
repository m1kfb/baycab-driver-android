package uk.co.baycab.driver.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uk.co.baycab.driver.R

/** Bay Lime app mark (lime rounded square with ink wave lines), from PR #3 launcher / splash assets. */
@Composable
fun BayCabMark(modifier: Modifier = Modifier, size: Dp = 72.dp) {
    Image(
        painter = painterResource(R.drawable.splash_icon),
        contentDescription = null,
        modifier = modifier.size(size),
    )
}