package uk.co.baycab.driver.ui.trip

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.co.baycab.driver.data.model.PlaceDto
import uk.co.baycab.driver.data.model.TripDto
import uk.co.baycab.driver.R
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.domain.driverActionLabelRes

class TripDetailViewModelLogicTest {
    @Test
    fun uiStateDetectsOfferAndNextAction() {
        val offer = TripDetailUiState(
            trip = TripDto(
                id = 1,
                status = "matching",
                pickup = PlaceDto(postcode = "LA4 4BU"),
                dropoff = PlaceDto(postcode = "LA1 5NW"),
            ),
        )
        assertTrue(offer.isOffer)
        assertEquals(TripStatus.Matching, offer.status)

        val active = TripDetailUiState(
            trip = TripDto(
                id = 2,
                status = "assigned",
                driverProfileId = 9,
            ),
            driverProfileId = 9,
        )
        assertEquals(TripStatus.EnRoute, active.nextTransition)
        assertEquals(R.string.action_on_my_way_pickup, active.actionLabelRes)
        assertEquals(driverActionLabelRes(TripStatus.Assigned), active.actionLabelRes)
    }

    @Test
    fun assignedTripShowsAdvanceAndDecline() {
        val assigned = TripDetailUiState(
            trip = TripDto(
                id = 3,
                status = "assigned",
                driverProfileId = 9,
            ),
            driverProfileId = 9,
        )
        assertTrue(assigned.canDecline)
        assertTrue(assigned.canAdvance)
        assertEquals(R.string.action_on_my_way_pickup, assigned.actionLabelRes)
    }
}