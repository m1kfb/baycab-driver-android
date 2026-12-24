package uk.co.baycab.driver.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.co.baycab.driver.data.model.PlaceDto
import uk.co.baycab.driver.data.model.TripDto

class DriverTripBucketsTest {
    private val driverId = 42L

    @Test
    fun splitsOffersActiveAndRecent() {
        val trips = listOf(
            trip(id = 1, status = "matching", driverProfileId = null),
            trip(id = 2, status = "assigned", driverProfileId = driverId),
            trip(id = 3, status = "completed", driverProfileId = driverId),
        )

        val buckets = DriverTripBuckets.from(trips, driverId)

        assertEquals(1, buckets.offers.size)
        assertEquals(2L, buckets.activeTrip?.id)
        assertEquals(1, buckets.recent.size)
    }

    @Test
    fun handlesAssignedTripsOnlyWhenOffersHiddenByBackend() {
        val trips = listOf(
            trip(id = 10, status = "assigned", driverProfileId = driverId),
            trip(id = 11, status = "completed", driverProfileId = driverId),
        )

        val buckets = DriverTripBuckets.from(trips, driverId)

        assertTrue(buckets.offers.isEmpty())
        assertEquals(10L, buckets.activeTrip?.id)
        assertEquals(1, buckets.recent.size)
    }

    @Test
    fun nextStatusChainForDriver() {
        assertEquals(TripStatus.EnRoute, TripStatus.Assigned.nextStatus)
        assertEquals(TripStatus.InProgress, TripStatus.EnRoute.nextStatus)
        assertEquals(TripStatus.Completed, TripStatus.InProgress.nextStatus)
        assertNull(TripStatus.Matching.nextStatus)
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