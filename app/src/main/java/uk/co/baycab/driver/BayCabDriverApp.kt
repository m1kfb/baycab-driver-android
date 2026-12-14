package uk.co.baycab.driver

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import uk.co.baycab.driver.data.SessionStore
import uk.co.baycab.driver.data.api.ApiClientFactory
import uk.co.baycab.driver.data.api.TokenProvider
import uk.co.baycab.driver.data.repository.AuthRepository
import uk.co.baycab.driver.data.repository.DriverRepository

class BayCabDriverApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(app: Application) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    val sessionStore = SessionStore(app)
    val tokenProvider = TokenProvider()
    val api = ApiClientFactory.create(
        tokenProvider = tokenProvider,
        onAuthFailure = {
            scope.launch {
                tokenProvider.token = null
                sessionStore.clear()
            }
        },
    )
    val authRepository = AuthRepository(api, tokenProvider, sessionStore)
    val driverRepository = DriverRepository(api)
}