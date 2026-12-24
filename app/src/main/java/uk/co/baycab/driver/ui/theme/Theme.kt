package uk.co.baycab.driver.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = BayTeal,
    onPrimary = BaySand,
    secondary = BayAmber,
    onSecondary = BayInk,
    background = BaySand,
    onBackground = BayInk,
    surface = BaySand,
    onSurface = BayInk,
    error = BayDanger,
)

private val DarkColors = darkColorScheme(
    primary = BayMist,
    onPrimary = BayInk,
    secondary = BayAmber,
    onSecondary = BayInk,
    background = BayInk,
    onBackground = BaySand,
    surface = BayNavy,
    onSurface = BaySand,
    error = BayDanger,
)

@Composable
fun BayCabDriverTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}