package uk.co.baycab.driver.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = BayTeal,
    onPrimary = Color.White,
    primaryContainer = BayMist,
    onPrimaryContainer = BayInk,
    secondary = BayAmber,
    onSecondary = BayInk,
    secondaryContainer = Color(0xFFFFE8B8),
    onSecondaryContainer = BayInk,
    background = BaySand,
    onBackground = BayInk,
    surface = Color.White,
    onSurface = BayInk,
    surfaceVariant = BayMist,
    onSurfaceVariant = BayNavy,
    error = BayDanger,
    onError = Color.White,
    outline = BayTeal.copy(alpha = 0.4f),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7AD4D0),
    onPrimary = BayInk,
    primaryContainer = BayTealDeep,
    onPrimaryContainer = Color.White,
    secondary = BayAmber,
    onSecondary = BayInk,
    background = Color(0xFF07181F),
    onBackground = Color.White,
    surface = Color(0xFF0E2A33),
    onSurface = Color.White,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

@Composable
fun BayCabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = BayTypography,
        content = content,
    )
}