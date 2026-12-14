package uk.co.baycab.driver.domain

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

    val driverLabel: String
        get() = when (this) {
            Requested -> "New request"
            Matching -> "Matching"
            Assigned -> "Assigned — head to pickup"
            EnRoute -> "En route to pickup"
            InProgress -> "Trip in progress"
            Completed -> "Completed"
            Cancelled -> "Cancelled"
            Unknown -> "Updating"
        }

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

fun driverTransitionButtonLabel(status: TripStatus): String? = when (status) {
    TripStatus.Assigned -> "On my way to pickup"
    TripStatus.EnRoute -> "Passenger picked up"
    TripStatus.InProgress -> "Complete trip"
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