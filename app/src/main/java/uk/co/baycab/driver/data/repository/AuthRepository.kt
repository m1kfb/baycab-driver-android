package uk.co.baycab.driver.data.repository

import uk.co.baycab.driver.BuildConfig
import uk.co.baycab.driver.data.SessionStore
import uk.co.baycab.driver.data.api.BayCabDriverApi
import uk.co.baycab.driver.data.api.TokenProvider
import uk.co.baycab.driver.data.model.LoginRequest
import uk.co.baycab.driver.data.model.UserDto

class AuthRepository(
    private val api: BayCabDriverApi,
    private val tokenProvider: TokenProvider,
    private val sessionStore: SessionStore,
) {
    fun restoreToken(token: String?) {
        tokenProvider.token = token
    }

    suspend fun login(email: String, password: String): Result<UserDto> = runCatching {
        val response = api.login(
            LoginRequest(
                email = email.trim(),
                password = password,
                deviceName = BuildConfig.DEVICE_NAME,
            ),
        )
        tokenProvider.token = response.token
        val me = api.me().data
        persist(me, response.token)
        me
    }.mapApiFailures()

    suspend fun refreshProfile(): Result<UserDto> = runCatching {
        val user = api.me().data
        val token = tokenProvider.token ?: error("Not signed in")
        persist(user, token)
        user
    }.mapApiFailures()

    suspend fun logout() {
        runCatching { api.logout() }
        tokenProvider.token = null
        sessionStore.clear()
    }

    private suspend fun persist(user: UserDto, token: String) {
        sessionStore.saveAuth(
            token = token,
            userId = user.id,
            userName = user.name,
            userEmail = user.email,
            driverProfileId = user.driverProfile?.id,
            isOnline = user.driverProfile?.isOnline ?: false,
        )
    }
}