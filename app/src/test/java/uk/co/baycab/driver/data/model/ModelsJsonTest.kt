package uk.co.baycab.driver.data.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import uk.co.baycab.driver.data.api.ApiClientFactory

class ModelsJsonTest {
    private val json: Json = ApiClientFactory.json

    @Test
    fun decodesDriverTripPayload() {
        val trip = json.decodeFromString<TripDto>(
            """
            {
              "id": 4,
              "status": "assigned",
              "driver_profile_id": 2,
              "pickup": { "lat": "54.07", "lng": "-2.85", "address": "Morecambe", "postcode": "LA4 4BU" },
              "dropoff": { "postcode": "LA1 5NW" },
              "estimated_fare_pence": 1200,
              "events": []
            }
            """.trimIndent(),
        )
        assertEquals(4L, trip.id)
        assertEquals("assigned", trip.status)
        assertEquals(1200, trip.estimatedFarePence)
        assertEquals(54.07, trip.pickup?.lat!!, 0.001)
    }

    @Test
    fun decodesDriverProfile() {
        val profile = json.decodeFromString<DriverProfileDto>(
            """{ "id": 1, "is_online": true, "team_id": 3 }""",
        )
        assertEquals(1L, profile.id)
        assertEquals(true, profile.isOnline)
    }
}