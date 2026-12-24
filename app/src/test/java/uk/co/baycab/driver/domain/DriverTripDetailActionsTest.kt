package uk.co.baycab.driver.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.co.baycab.driver.data.model.PlaceDto
import uk.co.baycab.driver.data.model.TripDto

class DriverTripDetailActionsTest {
    private val driverId = 42L

    @Test
    fun acceptOnlyOnUnassignedOpenOffers() {
        val offer = trip(id = 1, status = "matching", driverProfileId = null)
        assertTrue(DriverTripDetailActions.canAcceptOffer(offer))
        assertFalse(DriverTripDetailActions.canDeclineAssignment(offer, driverId))

        val assigned = trip(id = 2, status = "assigned", driverProfileId = driverId)
        assertFalse(DriverTripDetailActions.canAcceptOffer(assigned))
    }

    @Test
    fun declineOnlyOnAssignedTripsForCurrentDriver() {
        val assignedToDriver = trip(id = 3, status = "assigned", driverProfileId = driverId)
        assertTrue(DriverTripDetailActions.canDeclineAssignment(assignedToDriver, driverId))
        assertFalse(DriverTripDetailActions.canAcceptOffer(assignedToDriver))

        val assignedToOther = trip(id = 4, status = "assigned", driverProfileId = 99L)
        assertFalse(DriverTripDetailActions.canDeclineAssignment(assignedToOther, driverId))

        val enRoute = trip(id = 5, status = "en_route", driverProfileId = driverId)
        assertFalse(DriverTripDetailActions.canDeclineAssignment(enRoute, driverId))
    }

    private fun trip(id: Long, status: String, driverProfileId: Long?): TripDto =
        TripDto(
            id = id,
            status = status,
            driverProfileId = driverProfileId,
            pickup = PlaceDto(postcode = "LA4 4BU"),
            dropoff = PlaceDto(postcode = "LA1 5NW"),
            estimatedFarePence = 1000,
        )
}