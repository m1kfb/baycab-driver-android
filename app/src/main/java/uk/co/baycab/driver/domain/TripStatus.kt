package uk.co.baycab.driver.domain

import androidx.annotation.StringRes
import uk.co.baycab.driver.R

enum class TripStatus(val apiValue: String) {
    Requested("requested"),
    Matching("matching"),
    Assigned("assigned"),
    EnRoute("en_route"),
    InProgress("in_progress"),
    Completed("completed"),
    Cancelled("cancelled"),
    Unknown("unknown");

    val isTerminal: Boolean get() = this == Completed || this == Cancelled

    companion object {
        fun from(value: String?): TripStatus =
            entries.firstOrNull { it.apiValue == value } ?: Unknown
    }
}

fun nextDriverTransition(status: TripStatus): TripStatus? = when (status) {
    TripStatus.Assigned -> TripStatus.EnRoute
    TripStatus.EnRoute -> TripStatus.InProgress
    TripStatus.InProgress -> TripStatus.Completed
    else -> null
}

@StringRes
fun tripStatusLabelRes(status: TripStatus): Int = when (status) {
    TripStatus.Requested -> R.string.status_new_request
    TripStatus.Matching -> R.string.status_matching
    TripStatus.Assigned -> R.string.status_assigned_active
    TripStatus.EnRoute -> R.string.status_en_route_active
    TripStatus.InProgress -> R.string.status_in_progress_active
    TripStatus.Completed -> R.string.status_completed
    TripStatus.Cancelled -> R.string.status_cancelled
    TripStatus.Unknown -> R.string.status_updating
}

@StringRes
fun driverActionLabelRes(status: TripStatus): Int? = when (status) {
    TripStatus.Assigned -> R.string.action_on_my_way_pickup
    TripStatus.EnRoute -> R.string.action_passenger_picked_up
    TripStatus.InProgress -> R.string.action_complete_trip
    else -> null
}

fun isTripOffer(tripDriverProfileId: Long?, status: TripStatus): Boolean =
    tripDriverProfileId == null && (status == TripStatus.Requested || status == TripStatus.Matching)

fun isActiveTrip(tripDriverProfileId: Long?, myProfileId: Long?, status: TripStatus): Boolean =
    myProfileId != null && tripDriverProfileId == myProfileId && !status.isTerminal

fun formatPence(pence: Int?, currency: String? = "gbp"): String {
    if (pence == null) return "—"
    val abs = kotlin.math.abs(pence)
    val major = abs / 100
    val minor = abs % 100
    val symbol = when (currency?.lowercase()) {
        "gbp", null -> "£"
        "eur" -> "€"
        "usd" -> "$"
        else -> "${currency.uppercase()} "
    }
    val sign = if (pence < 0) "-" else ""
    return "$sign$symbol$major.${minor.toString().padStart(2, '0')}"
}

data class PlaceSummary(
    val line: String,
    val lat: Double?,
    val lng: Double?,
) {
    val hasCoordinates: Boolean get() = lat != null && lng != null

    companion object {
        fun from(
            address: String?,
            postcode: String?,
            lat: Double?,
            lng: Double?,
        ): PlaceSummary = PlaceSummary(
            line = listOfNotNull(address, postcode).joinToString(", ").ifBlank { postcode ?: "—" },
            lat = lat,
            lng = lng,
        )
    }
}