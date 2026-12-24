package uk.co.baycab.driver.ui.navigation

object SessionAuthGate {
    const val ROUTE_LOGIN = "login"
    const val ROUTE_HOME = "home"

    /**
     * Returns a navigation target when auth state and [currentRoute] are out of sync.
     * Returns null while [sessionLoaded] is false, or when no redirect is needed.
     */
    fun redirectTarget(
        sessionLoaded: Boolean,
        isLoggedIn: Boolean,
        currentRoute: String?,
    ): String? {
        if (!sessionLoaded) return null
        val onLogin = currentRoute == ROUTE_LOGIN
        return when {
            !isLoggedIn && !onLogin -> ROUTE_LOGIN
            isLoggedIn && (currentRoute == null || onLogin) -> ROUTE_HOME
            else -> null
        }
    }
}