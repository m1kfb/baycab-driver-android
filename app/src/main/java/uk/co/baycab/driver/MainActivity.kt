package uk.co.baycab.driver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import uk.co.baycab.driver.data.PersistedSession
import uk.co.baycab.driver.ui.auth.AuthScreen
import uk.co.baycab.driver.ui.auth.AuthViewModel
import uk.co.baycab.driver.ui.home.HomeScreen
import uk.co.baycab.driver.ui.home.HomeViewModel
import uk.co.baycab.driver.ui.navigation.SessionAuthGate
import uk.co.baycab.driver.ui.theme.BayCabDriverTheme
import uk.co.baycab.driver.ui.theme.BayInk
import uk.co.baycab.driver.ui.theme.BayLime
import uk.co.baycab.driver.ui.trip.TripDetailScreen
import uk.co.baycab.driver.ui.trip.TripDetailViewModel

class MainActivity : ComponentActivity() {
    private val container: AppContainer
        get() = (application as BayCabDriverApp).container

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BayCabDriverTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DriverNav(container)
                }
            }
        }
    }
}

@Composable
private fun DriverNav(container: AppContainer) {
    val session by container.sessionStore.session.collectAsStateWithLifecycle(initialValue = null)
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(session?.isLoggedIn, currentRoute) {
        val loaded = session ?: return@LaunchedEffect
        val target = SessionAuthGate.redirectTarget(
            sessionLoaded = true,
            isLoggedIn = loaded.isLoggedIn,
            currentRoute = currentRoute,
        )
        if (target != null) {
            navController.navigate(target) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val currentSession = session
    if (currentSession == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BayInk),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = BayLime)
        }
        return
    }

    // Before NavHost composes Home/Trip (and their ViewModels fire API calls), mirror the saved token
    // into TokenProvider. LaunchedEffect runs too late — after the first composition frame.
    // Only when the persisted token changes — avoid overwriting a fresh login token on recomposition.
    remember(currentSession.token) {
        container.authRepository.restoreToken(currentSession.token)
        true
    }

    NavHost(
        navController = navController,
        startDestination = if (currentSession.isLoggedIn) SessionAuthGate.ROUTE_HOME else SessionAuthGate.ROUTE_LOGIN,
    ) {
        composable(SessionAuthGate.ROUTE_LOGIN) {
            val vm: AuthViewModel = viewModel(
                factory = simpleFactory { AuthViewModel(container.authRepository) },
            )
            AuthScreen(
                viewModel = vm,
                onLoggedIn = {
                    vm.consumeLoggedIn()
                    navController.navigate(SessionAuthGate.ROUTE_HOME) {
                        popUpTo(SessionAuthGate.ROUTE_LOGIN) { inclusive = true }
                    }
                },
            )
        }
        composable(SessionAuthGate.ROUTE_HOME) {
            HomeRoute(
                container = container,
                session = currentSession,
                onLogout = {
                    scope.launch {
                        container.authRepository.logout()
                        navController.navigate(SessionAuthGate.ROUTE_LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                },
                onOpenTrip = { id -> navController.navigate("trip/$id") },
            )
        }
        composable(
            route = "trip/{tripId}",
            arguments = listOf(navArgument("tripId") { type = NavType.LongType }),
        ) { entry ->
            val tripId = entry.arguments?.getLong("tripId") ?: return@composable
            val vm: TripDetailViewModel = viewModel(
                key = "trip-$tripId",
                factory = simpleFactory {
                    TripDetailViewModel(tripId, container.driverRepository)
                },
            )
            val state by vm.state.collectAsStateWithLifecycle()
            TripDetailScreen(
                state = state,
                currentDriverProfileId = currentSession.driverProfileId,
                onBack = { navController.popBackStack() },
                onRefresh = vm::load,
                onAccept = vm::accept,
                onDecline = { vm.decline(onDeclined = { navController.popBackStack() }) },
                onAdvanceStatus = vm::advanceStatus,
            )
        }
    }
}

@Composable
private fun HomeRoute(
    container: AppContainer,
    session: PersistedSession,
    onLogout: () -> Unit,
    onOpenTrip: (Long) -> Unit,
) {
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
        onLogout = onLogout,
        onOpenTrip = onOpenTrip,
        onAcceptTrip = { trip -> vm.acceptTrip(trip) { id -> onOpenTrip(id) } },
        onLifecycleVisible = vm::onVisible,
        onLifecycleHidden = vm::onHidden,
    )
}

private fun <T : androidx.lifecycle.ViewModel> simpleFactory(create: () -> T) =
    object : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <V : androidx.lifecycle.ViewModel> create(modelClass: Class<V>): V = create() as V
    }