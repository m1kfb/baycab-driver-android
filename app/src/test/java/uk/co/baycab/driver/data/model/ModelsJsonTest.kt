package uk.co.baycab.driver.data.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.co.baycab.driver.data.api.ApiClientFactory

class ModelsJsonTest {
    private val json: Json = ApiClientFactory.json

    @Test
    fun decodesDriverLoginResponse() {
        val body = """
            {
              "token": "secret",
              "user": {
                "id": 4,
                "name": "Alex Driver",
                "email": "alex@example.com",
                "account_type": "driver",
                "driver_profile": {
                  "id": 9,
                  "is_online": false
                }
              }
            }
        """.trimIndent()

        val parsed = json.decodeFromString<AuthResponse>(body)
        assertEquals("secret", parsed.token)
        assertEquals(9L, parsed.user.driverProfile?.id)
        assertEquals("driver", parsed.user.accountType)
    }

    @Test
    fun decodesDriverTripsPage() {
        val body = """
            {
              "data": [
                {
                  "id": 3,
                  "status": "matching",
                  "pickup": { "lat": 54.07, "lng": -2.85, "postcode": "LA4 4BU" },
                  "dropoff": { "lat": 54.05, "lng": -2.80, "postcode": "LA1 5NW" },
                  "estimated_fare_pence": 1450,
                  "events": []
                }
              ],
              "meta": { "current_page": 1, "last_page": 1, "total": 1 }
            }
        """.trimIndent()

        val page = json.decodeFromString<PaginatedEnvelope<TripDto>>(body)
        assertEquals(1, page.data.size)
        assertEquals("matching", page.data.first().status)
        assertEquals(1450, page.data.first().estimatedFarePence)
    }

    @Test
    fun transitionRequestOmitsNullFinalFarePence() {
        val encoded = json.encodeToString(
            TransitionRequest.serializer(),
            TransitionRequest(status = "completed"),
        )
        assertTrue(encoded.contains("\"status\":\"completed\""))
        assertTrue(!encoded.contains("final_fare_pence"))
    }

    @Test
    fun transitionRequestEncodesNonNegativeFinalFarePence() {
        val encoded = json.encodeToString(
            TransitionRequest.serializer(),
            TransitionRequest(status = "completed", finalFarePence = 1850),
        )
        assertTrue(encoded.contains("\"final_fare_pence\":1850"))
    }

    @Test
    fun decodesPresenceEnvelope() {
        val body = """
            { "data": { "id": 9, "is_online": true, "team_id": 2 } }
        """.trimIndent()
        val profile = json.decodeFromString<DataEnvelope<DriverProfileDto>>(body).data
        assertTrue(profile.isOnline)
        assertEquals(2L, profile.teamId)
    }
}