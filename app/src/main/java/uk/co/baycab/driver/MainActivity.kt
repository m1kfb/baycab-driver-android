package uk.co.baycab.driver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import uk.co.baycab.driver.ui.auth.AuthScreen
import uk.co.baycab.driver.ui.auth.AuthViewModel
import uk.co.baycab.driver.ui.components.DebugEnvBanner
import uk.co.baycab.driver.ui.dispatch.DispatchScreen
import uk.co.baycab.driver.ui.dispatch.DispatchViewModel
import uk.co.baycab.driver.ui.theme.BayCabTheme
import uk.co.baycab.driver.ui.trip.TripDetailScreen
import uk.co.baycab.driver.ui.trip.TripDetailViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BayCabTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DriverNav()
                }
            }
        }
    }
}

private object Routes {
    const val AUTH = "auth"
    const val DISPATCH = "dispatch"
    const val TRIP = "trip/{tripId}"

    fun trip(id: Long) = "trip/$id"
}

@Composable
private fun DriverNav() {
    val app = LocalContext.current.applicationContext as BayCabDriverApp
    val container = app.container
    val session by container.sessionStore.session.collectAsStateWithLifecycle(initialValue = null)
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    LaunchedEffect(session?.token) {
        container.authRepository.restoreToken(session?.token)
    }

    LaunchedEffect(session?.isLoggedIn) {
        val current = session ?: return@LaunchedEffect
        val route = navController.currentDestination?.route
        if (!current.isLoggedIn && route != Routes.AUTH) {
            navController.navigate(Routes.AUTH) {
                popUpTo(0) { inclusive = true }
            }
        } else if (current.isLoggedIn && (route == null || route == Routes.AUTH)) {
            navController.navigate(Routes.DISPATCH) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val currentSession = session
    if (currentSession == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(topBar = { DebugEnvBanner() }) { padding ->
        NavHost(
            navController = navController,
            startDestination = if (currentSession.isLoggedIn) Routes.DISPATCH else Routes.AUTH,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.AUTH) {
                val vm: AuthViewModel = viewModel(factory = AuthViewModel.factory(container.authRepository))
                AuthScreen(vm)
            }
            composable(Routes.DISPATCH) {
                val vm: DispatchViewModel = viewModel(
                    factory = DispatchViewModel.factory(
                        container.authRepository,
                        container.driverRepository,
                        container.sessionStore,
                        currentSession.userName,
                        currentSession.driverProfileId,
                        currentSession.isOnline,
                    ),
                )
                DispatchScreen(
                    viewModel = vm,
                    onOpenTrip = { id -> navController.navigate(Routes.trip(id)) },
                    onLogout = { scope.launch { container.authRepository.logout() } },
                )
            }
            composable(
                route = Routes.TRIP,
                arguments = listOf(navArgument("tripId") { type = NavType.LongType }),
            ) { entry ->
                val tripId = entry.arguments?.getLong("tripId") ?: return@composable
                val vm: TripDetailViewModel = viewModel(
                    factory = TripDetailViewModel.factory(
                        container.driverRepository,
                        tripId,
                        currentSession.driverProfileId,
                    ),
                )
                TripDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}