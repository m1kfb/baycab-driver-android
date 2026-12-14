package uk.co.baycab.driver.data.repository

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import uk.co.baycab.driver.data.api.ApiClientFactory
import uk.co.baycab.driver.data.api.TokenProvider
import uk.co.baycab.driver.domain.TripStatus

class DriverRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: DriverRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val token = TokenProvider().apply { token = "driver-token" }
        val api = ApiClientFactory.create(token, baseUrl = server.url("/").toString())
        repository = DriverRepository(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun presencePatchSendsOnlineFlag() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    { "data": { "id": 1, "is_online": true } }
                    """.trimIndent(),
                ),
        )

        val profile = repository.setOnline(true).getOrThrow()
        assertTrue(profile.isOnline)
        val recorded = server.takeRequest()
        assertEquals("/api/v1/driver/presence", recorded.path)
        assertEquals("PATCH", recorded.method)
        assertEquals("Bearer driver-token", recorded.getHeader("Authorization"))
        assertTrue(recorded.body.readUtf8().contains("\"is_online\":true"))
    }

    @Test
    fun acceptHitsDriverAcceptEndpoint() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "data": {
                        "id": 9,
                        "status": "assigned",
                        "driver_profile_id": 2,
                        "pickup": { "lat": 54.0, "lng": -2.8, "postcode": "LA4 4BU" },
                        "dropoff": { "lat": 54.1, "lng": -2.7, "postcode": "LA1 5NW" },
                        "events": []
                      }
                    }
                    """.trimIndent(),
                ),
        )

        val trip = repository.acceptTrip(9).getOrThrow()
        assertEquals(9L, trip.id)
        assertEquals("assigned", trip.status)
        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/api/v1/driver/trips/9/accept", recorded.path)
    }

    @Test
    fun transitionPostsStatusPayload() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    { "data": { "id": 9, "status": "en_route", "events": [] } }
                    """.trimIndent(),
                ),
        )

        val trip = repository.transitionTrip(9, TripStatus.EnRoute).getOrThrow()
        assertEquals("en_route", trip.status)
        val recorded = server.takeRequest()
        assertEquals("/api/v1/driver/trips/9/transition", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("en_route"))
    }
}