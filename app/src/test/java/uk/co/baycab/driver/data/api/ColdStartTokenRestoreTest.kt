package uk.co.baycab.driver.data.api

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/**
 * Guards the cold-start race fixed in [uk.co.baycab.driver.MainActivity]: persisted token must be
 * restored into [TokenProvider] (via [uk.co.baycab.driver.data.repository.AuthRepository.restoreToken])
 * before the first authenticated API call (e.g. GET /me).
 */
class ColdStartTokenRestoreTest {
    private lateinit var server: MockWebServer
    private lateinit var tokenProvider: TokenProvider
    private lateinit var api: BayCabApi
    private var authFailureInvoked = false

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        tokenProvider = TokenProvider()
        authFailureInvoked = false
        api = ApiClientFactory.create(
            tokenProvider = tokenProvider,
            baseUrl = server.url("/").toString(),
            onAuthFailure = { authFailureInvoked = true },
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun meRequestWithoutRestoredToken_hasNoAuthorizationHeader() = runBlocking {
        server.enqueue(meSuccessResponse())

        tokenProvider.token = null
        api.me()

        val request = server.takeRequest()
        assertEquals("/api/v1/me", request.path)
        assertNull(request.getHeader("Authorization"))
    }

    @Test
    fun meRequestAfterRestoreToken_attachesBearerAndSurvives200() = runBlocking {
        server.enqueue(meSuccessResponse())

        val savedToken = "persisted-session-token"
        restoreTokenLikeColdStart(savedToken)

        api.me()

        val request = server.takeRequest()
        assertEquals("/api/v1/me", request.path)
        assertEquals("Bearer $savedToken", request.getHeader("Authorization"))
        assertFalse(authFailureInvoked)
    }

    @Test
    fun meRequestAfterRestoreToken_nullTokenOmitsHeader() = runBlocking {
        server.enqueue(meSuccessResponse())

        restoreTokenLikeColdStart(null)

        api.me()

        val request = server.takeRequest()
        assertNull(request.getHeader("Authorization"))
    }

    /** Mirrors [uk.co.baycab.driver.data.repository.AuthRepository.restoreToken]. */
    private fun restoreTokenLikeColdStart(token: String?) {
        tokenProvider.token = token
    }

    private fun meSuccessResponse(): MockResponse =
        MockResponse()
            .setResponseCode(200)
            .setBody(
                """
                {
                  "data": {
                    "id": 1,
                    "name": "Driver",
                    "email": "driver@baycab.co.uk"
                  }
                }
                """.trimIndent(),
            )
}