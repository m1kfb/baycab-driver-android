package uk.co.baycab.driver.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionAuthGateTest {
    @Test
    fun returnsNullWhileSessionLoading() {
        assertNull(SessionAuthGate.redirectTarget(sessionLoaded = false, isLoggedIn = false, currentRoute = "home"))
        assertNull(SessionAuthGate.redirectTarget(sessionLoaded = false, isLoggedIn = true, currentRoute = null))
    }

    @Test
    fun loggedOutOnProtectedRouteRedirectsToLogin() {
        assertEquals(
            SessionAuthGate.ROUTE_LOGIN,
            SessionAuthGate.redirectTarget(sessionLoaded = true, isLoggedIn = false, currentRoute = "home"),
        )
        assertEquals(
            SessionAuthGate.ROUTE_LOGIN,
            SessionAuthGate.redirectTarget(sessionLoaded = true, isLoggedIn = false, currentRoute = "trip/42"),
        )
    }

    @Test
    fun loggedOutOnLoginStays() {
        assertNull(
            SessionAuthGate.redirectTarget(sessionLoaded = true, isLoggedIn = false, currentRoute = "login"),
        )
    }

    @Test
    fun loggedInOnLoginRedirectsToHome() {
        assertEquals(
            SessionAuthGate.ROUTE_HOME,
            SessionAuthGate.redirectTarget(sessionLoaded = true, isLoggedIn = true, currentRoute = "login"),
        )
    }

    @Test
    fun loggedInWithNullRouteRedirectsToHome() {
        assertEquals(
            SessionAuthGate.ROUTE_HOME,
            SessionAuthGate.redirectTarget(sessionLoaded = true, isLoggedIn = true, currentRoute = null),
        )
    }

    @Test
    fun loggedInOnHomeStays() {
        assertNull(
            SessionAuthGate.redirectTarget(sessionLoaded = true, isLoggedIn = true, currentRoute = "home"),
        )
    }
}