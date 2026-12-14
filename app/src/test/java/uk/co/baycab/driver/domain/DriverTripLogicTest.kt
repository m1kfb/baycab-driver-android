package uk.co.baycab.driver.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DriverTripLogicTest {
    @Test
    fun nextDriverTransition_followsApiStatuses() {
        assertEquals(TripStatus.EnRoute, nextDriverTransition(TripStatus.Assigned))
        assertEquals(TripStatus.InProgress, nextDriverTransition(TripStatus.EnRoute))
        assertEquals(TripStatus.Completed, nextDriverTransition(TripStatus.InProgress))
        assertNull(nextDriverTransition(TripStatus.Requested))
    }

    @Test
    fun offerDetection() {
        assertTrue(isTripOffer(null, TripStatus.Matching))
        assertFalse(isTripOffer(5L, TripStatus.Matching))
    }

    @Test
    fun activeTripDetection() {
        assertTrue(isActiveTrip(2L, 2L, TripStatus.EnRoute))
        assertFalse(isActiveTrip(2L, 3L, TripStatus.EnRoute))
        assertFalse(isActiveTrip(2L, 2L, TripStatus.Completed))
    }
}