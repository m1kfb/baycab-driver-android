package uk.co.baycab.driver.data.repository

import uk.co.baycab.driver.BuildConfig
import uk.co.baycab.driver.data.SessionStore
import uk.co.baycab.driver.data.api.BayCabApi
import uk.co.baycab.driver.data.api.TokenProvider
import uk.co.baycab.driver.data.model.LoginRequest
import uk.co.baycab.driver.data.model.UserDto

class AuthRepository(
    private val api: BayCabApi,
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
        persist(response.token, response.user)
        response.user
    }.mapApiFailures()

    suspend fun refreshProfile(): Result<UserDto> = runCatching {
        val user = api.me().data
        tokenProvider.token?.let { token ->
            sessionStore.saveAuth(
                token = token,
                userId = user.id,
                userName = user.name,
                userEmail = user.email,
                driverProfileId = user.driverProfile?.id,
                isOnline = user.driverProfile?.isOnline ?: false,
            )
        }
        user
    }.mapApiFailures()

    suspend fun logout() {
        runCatching { api.logout() }
        tokenProvider.token = null
        sessionStore.clear()
    }

    private suspend fun persist(token: String, user: UserDto) {
        tokenProvider.token = token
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