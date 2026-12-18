package uk.co.baycab.driver.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// BayCab "Bay Lime" design tokens.
// EXISTING = exact values from the website: m1kfb/baycab tailwind.config.js theme.extend.colors.bay (commit 02e574a).
// NEW      = proposed for mobile (not in the website config yet). Hex values are checked in theme-spec.md.

// ---- EXISTING (website tokens) ----
val BayLime = Color(0xFF34E87C)  // bay.lime
val BayInk = Color(0xFF07140F)  // bay.ink
val BayForest = Color(0xFF0E2A1F)  // bay.forest
val BayMoss = Color(0xFF163C2C)  // bay.moss
val BayMist = Color(0xFFE7F8EE)  // bay.mist
val BayMuted = Color(0xFF9BB5A8)  // bay.muted
val BayWhite = Color(0xFFFFFFFF)  // white

// ---- NEW (proposed for mobile) ----
val BayMutedOnLight = Color(0xFF486657)
val BayGreenDeep = Color(0xFF0B6B35)
val BayBorderLight = Color(0xFFC4E6D2)
val BayBorderDark = Color(0xFF235240)
val BayErrorLight = Color(0xFFB3261E)
val BayErrorDark = Color(0xFFFF8A80)
val BayOutlineLight = Color(0xFF5F7D6D)
val BayOutlineDark = Color(0xFF6F9783)
val BayErrorContainerLight = Color(0xFFFBE3E0)
val BayOnErrorContainerLight = Color(0xFF6B1510)
val BayErrorContainerDark = Color(0xFF5A1C17)
val BayOnErrorContainerDark = Color(0xFFFFDAD6)
val BaySurfaceLow = Color(0xFFF7FDF9)
val BayPlateYellow = Color(0xFFFFD21F)

// ---- Legacy aliases so the current screens keep compiling during migration (delete in PR 3 once no screen uses them) ----
@Deprecated("Placeholder palette. Use BayForest.") val BayNavy = BayForest
@Deprecated("Placeholder palette. Use BayGreenDeep.") val BayTeal = BayGreenDeep
@Deprecated("Placeholder palette. Use BayMoss.") val BayTealDeep = BayMoss
@Deprecated("Placeholder palette. Use BayMist.") val BaySand = BayMist
@Deprecated("Placeholder palette. Use BayLime.") val BayAmber = BayLime
@Deprecated("Placeholder palette. Use BayErrorLight / colorScheme.error.") val BayDanger = BayErrorLight
@Deprecated("Placeholder palette. Use MaterialTheme.bay.success.") val BaySuccess = BayGreenDeep

/** NEW: replaces the navy-to-teal auth gradient. Dark brand backdrop for sign-in. */
val ScreenGradient = Brush.verticalGradient(colors = listOf(BayForest, BayInk))

/** Colours that Material 3 has no role for. Read with MaterialTheme.bay. */
@Immutable
data class BayExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    /** Booking / live-trip bottom sheets are always forest, in light and dark. */
    val sheet: Color,
    val sheetRaised: Color,
    val onSheet: Color,
    val onSheetMuted: Color,
    val sheetBorder: Color,
    val cta: Color,
    val onCta: Color,
    val mapPickup: Color,
    val mapDropoff: Color,
    val mapRoute: Color,
    val mapDriver: Color,
    val plate: Color,
    val onPlate: Color,
)

val BayExtendedLight = BayExtendedColors(
    success = BayGreenDeep, onSuccess = BayWhite, successContainer = BayBorderLight, onSuccessContainer = BayInk,
    sheet = BayForest, sheetRaised = BayMoss, onSheet = BayWhite, onSheetMuted = BayMuted, sheetBorder = BayBorderDark,
    cta = BayLime, onCta = BayInk,
    mapPickup = BayGreenDeep, mapDropoff = BayInk, mapRoute = BayGreenDeep, mapDriver = BayLime,
    plate = BayPlateYellow, onPlate = BayInk,
)

val BayExtendedDark = BayExtendedColors(
    success = BayLime, onSuccess = BayInk, successContainer = BayMoss, onSuccessContainer = BayMist,
    sheet = BayForest, sheetRaised = BayMoss, onSheet = BayWhite, onSheetMuted = BayMuted, sheetBorder = BayBorderDark,
    cta = BayLime, onCta = BayInk,
    mapPickup = BayLime, mapDropoff = BayWhite, mapRoute = BayLime, mapDriver = BayLime,
    plate = BayPlateYellow, onPlate = BayInk,
)

val LocalBayColors = staticCompositionLocalOf { BayExtendedLight }

val MaterialTheme.bay: BayExtendedColors
    @Composable @ReadOnlyComposable get() = LocalBayColors.current
