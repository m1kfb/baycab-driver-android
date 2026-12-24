package uk.co.baycab.driver.domain

import uk.co.baycab.driver.data.model.TripDto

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
            EnRoute -> "En route / at pickup"
            InProgress -> "Passenger on board"
            Completed -> "Completed"
            Cancelled -> "Cancelled"
            Unknown -> "Updating"
        }

    val nextActionLabel: String?
        get() = when (this) {
            Assigned -> "Start navigation to pickup"
            EnRoute -> "Passenger picked up"
            InProgress -> "Complete trip"
            else -> null
        }

    val nextStatus: TripStatus?
        get() = when (this) {
            Assigned -> EnRoute
            EnRoute -> InProgress
            InProgress -> Completed
            else -> null
        }

    companion object {
        fun from(value: String?): TripStatus =
            entries.firstOrNull { it.apiValue == value } ?: Unknown
    }
}

object DriverTripDetailActions {
    fun canAcceptOffer(trip: TripDto): Boolean {
        val status = TripStatus.from(trip.status)
        return trip.driverProfileId == null &&
            status in setOf(TripStatus.Requested, TripStatus.Matching)
    }

    fun canDeclineAssignment(trip: TripDto, driverProfileId: Long?): Boolean {
        if (driverProfileId == null) return false
        return trip.driverProfileId == driverProfileId &&
            TripStatus.from(trip.status) == TripStatus.Assigned
    }
}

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

data class DriverTripBuckets(
    val activeTrip: TripDto?,
    val offers: List<TripDto>,
    val recent: List<TripDto>,
) {
    companion object {
        private val offerStatuses = setOf(TripStatus.Requested, TripStatus.Matching)

        fun from(trips: List<TripDto>, driverProfileId: Long?): DriverTripBuckets {
            val active = trips.firstOrNull { trip ->
                val status = TripStatus.from(trip.status)
                trip.driverProfileId == driverProfileId && !status.isTerminal
            }
            val offers = trips.filter { trip ->
                trip.driverProfileId == null &&
                    TripStatus.from(trip.status) in offerStatuses
            }
            val recent = trips.filter { trip ->
                val status = TripStatus.from(trip.status)
                trip.driverProfileId == driverProfileId && status.isTerminal
            }.take(5)
            return DriverTripBuckets(activeTrip = active, offers = offers, recent = recent)
        }
    }
}