package uk.co.baycab.driver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import uk.co.baycab.driver.data.PersistedSession
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import uk.co.baycab.driver.ui.auth.AuthScreen
import uk.co.baycab.driver.ui.auth.AuthViewModel
import uk.co.baycab.driver.ui.home.HomeScreen
import uk.co.baycab.driver.ui.home.HomeViewModel
import uk.co.baycab.driver.ui.theme.BayCabDriverTheme
import uk.co.baycab.driver.ui.trip.TripDetailScreen
import uk.co.baycab.driver.ui.trip.TripDetailViewModel

class MainActivity : ComponentActivity() {
    private val container: AppContainer
        get() = (application as BayCabDriverApp).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val startLoggedIn = runBlocking {
            val session = container.sessionStore.session.first()
            container.authRepository.restoreToken(session.token)
            session.isLoggedIn
        }

        setContent {
            BayCabDriverTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = if (startLoggedIn) "home" else "login",
                ) {
                    composable("login") {
                        val vm: AuthViewModel = viewModel(
                            factory = simpleFactory { AuthViewModel(container.authRepository) },
                        )
                        val state by vm.state.collectAsStateWithLifecycle()
                        AuthScreen(
                            state = state,
                            onEmailChange = vm::onEmailChange,
                            onPasswordChange = vm::onPasswordChange,
                            onLogin = vm::login,
                            onLoggedIn = {
                                vm.consumeLoggedIn()
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                        )
                    }
                    composable("home") {
                        val scope = rememberCoroutineScope()
                        val session by container.sessionStore.session.collectAsStateWithLifecycle(
                            initialValue = PersistedSession(null, null, null, null, null, false),
                        )
                        LaunchedEffect(session.isLoggedIn) {
                            if (!session.isLoggedIn) {
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        }
                        val vm: HomeViewModel = viewModel(
                            key = session.userId?.toString() ?: "home",
                            factory = simpleFactory {
                                HomeViewModel(
                                    driverRepository = container.driverRepository,
                                    authRepository = container.authRepository,
                                    sessionStore = container.sessionStore,
                                    session = session,
                                )
                            },
                        )
                        val state by vm.state.collectAsStateWithLifecycle()
                        HomeScreen(
                            state = state,
                            onToggleOnline = vm::setOnline,
                            onRefresh = { vm.refresh() },
                            onLogout = {
                                scope.launch {
                                    container.authRepository.logout()
                                    navController.navigate("login") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            },
                            onOpenTrip = { id -> navController.navigate("trip/$id") },
                            onAcceptTrip = { trip -> vm.acceptTrip(trip) { id -> navController.navigate("trip/$id") } },
                            onLifecycleVisible = vm::onVisible,
                            onLifecycleHidden = vm::onHidden,
                        )
                    }
                    composable(
                        route = "trip/{tripId}",
                        arguments = listOf(navArgument("tripId") { type = NavType.LongType }),
                    ) { entry ->
                        val tripId = entry.arguments?.getLong("tripId") ?: return@composable
                        val session by container.sessionStore.session.collectAsStateWithLifecycle(
                            initialValue = PersistedSession(null, null, null, null, null, false),
                        )
                        val vm: TripDetailViewModel = viewModel(
                            key = "trip-$tripId",
                            factory = simpleFactory {
                                TripDetailViewModel(tripId, container.driverRepository)
                            },
                        )
                        val state by vm.state.collectAsStateWithLifecycle()
                        TripDetailScreen(
                            state = state,
                            currentDriverProfileId = session.driverProfileId,
                            onBack = { navController.popBackStack() },
                            onRefresh = vm::load,
                            onAccept = vm::accept,
                            onDecline = { vm.decline(onDeclined = { navController.popBackStack() }) },
                            onAdvanceStatus = vm::advanceStatus,
                        )
                    }
                }
            }
        }
    }
}

private fun <T : androidx.lifecycle.ViewModel> simpleFactory(create: () -> T) =
    object : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <V : androidx.lifecycle.ViewModel> create(modelClass: Class<V>): V = create() as V
    }