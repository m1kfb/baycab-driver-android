package uk.co.baycab.driver.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DriverLightColors = lightColorScheme(
    primary = BayGreenDeep,
    onPrimary = BayWhite,
    primaryContainer = BayBorderLight,
    onPrimaryContainer = BayInk,
    secondary = BayForest,
    onSecondary = BayWhite,
    secondaryContainer = BayBorderLight,
    onSecondaryContainer = BayInk,
    tertiary = BayLime,
    onTertiary = BayInk,
    tertiaryContainer = BayForest,
    onTertiaryContainer = BayLime,
    error = BayErrorLight,
    onError = BayWhite,
    errorContainer = BayErrorContainerLight,
    onErrorContainer = BayOnErrorContainerLight,
    background = BayMist,
    onBackground = BayInk,
    surface = BayMist,
    onSurface = BayInk,
    surfaceVariant = BayBorderLight,
    onSurfaceVariant = BayMutedOnLight,
    outline = BayOutlineLight,
    outlineVariant = BayBorderLight,
    scrim = BayInk,
    inverseSurface = BayForest,
    inverseOnSurface = BayWhite,
    inversePrimary = BayLime,
    surfaceTint = Color.Transparent,
    surfaceBright = BayWhite,
    surfaceDim = BayBorderLight,
    surfaceContainerLowest = BayWhite,
    surfaceContainerLow = BaySurfaceLow,
    surfaceContainer = BayWhite,
    surfaceContainerHigh = BayWhite,
    surfaceContainerHighest = BayWhite,
)

private val DriverDarkColors = darkColorScheme(
    primary = BayLime,
    onPrimary = BayInk,
    primaryContainer = BayMoss,
    onPrimaryContainer = BayMist,
    secondary = BayMuted,
    onSecondary = BayInk,
    secondaryContainer = BayBorderDark,
    onSecondaryContainer = BayWhite,
    tertiary = BayWhite,
    onTertiary = BayInk,
    tertiaryContainer = BayForest,
    onTertiaryContainer = BayLime,
    error = BayErrorDark,
    onError = BayInk,
    errorContainer = BayErrorContainerDark,
    onErrorContainer = BayOnErrorContainerDark,
    background = BayInk,
    onBackground = BayWhite,
    surface = BayInk,
    onSurface = BayWhite,
    surfaceVariant = BayMoss,
    onSurfaceVariant = BayMuted,
    outline = BayOutlineDark,
    outlineVariant = BayBorderDark,
    scrim = BayInk,
    inverseSurface = BayMist,
    inverseOnSurface = BayInk,
    inversePrimary = BayGreenDeep,
    surfaceTint = Color.Transparent,
    surfaceBright = BayMoss,
    surfaceDim = BayInk,
    surfaceContainerLowest = BayInk,
    surfaceContainerLow = BayForest,
    surfaceContainer = BayForest,
    surfaceContainerHigh = BayMoss,
    surfaceContainerHighest = BayForest,
)

val BayShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** The driver app is dark-first (night driving, glanceable). Light is available as a user setting. */
enum class DriverThemeMode { Dark, Light, System }

/**
 * Entry point is named BayCabTheme so PR #2's existing call site (MainActivity: BayCabTheme { ... }) compiles unchanged;
 * with no argument it renders the dark scheme (PR #2's old default followed the system setting).
 */
@Composable
fun BayCabTheme(
    themeMode: DriverThemeMode = DriverThemeMode.Dark,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        DriverThemeMode.Dark -> true
        DriverThemeMode.Light -> false
        DriverThemeMode.System -> isSystemInDarkTheme()
    }
    CompositionLocalProvider(LocalBayColors provides if (dark) BayExtendedDark else BayExtendedLight) {
        MaterialTheme(
            colorScheme = if (dark) DriverDarkColors else DriverLightColors,
            typography = BayTypography,
            shapes = BayShapes,
            content = content,
        )
    }
}

/**
 * The booking and live-trip bottom sheets are forest in BOTH light and dark mode (as the website's booking card).
 * Wrap the sheet's content in this so M3 components inside get the dark scheme (lime primary buttons, white text).
 */
@Composable
fun BaySheetTheme(content: @Composable () -> Unit) = BayCabTheme(themeMode = DriverThemeMode.Dark, content = content)