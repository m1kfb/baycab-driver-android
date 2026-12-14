package uk.co.baycab.driver.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import uk.co.baycab.driver.data.PersistedSession
import uk.co.baycab.driver.data.SessionStore
import uk.co.baycab.driver.data.model.TripDto
import uk.co.baycab.driver.data.repository.AuthRepository
import uk.co.baycab.driver.data.repository.DriverRepository
import uk.co.baycab.driver.domain.DriverTripBuckets

data class HomeUiState(
    val driverName: String = "",
    val isOnline: Boolean = false,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isTogglingOnline: Boolean = false,
    val error: String? = null,
    val buckets: DriverTripBuckets = DriverTripBuckets(null, emptyList(), emptyList()),
)

class HomeViewModel(
    private val driverRepository: DriverRepository,
    private val authRepository: AuthRepository,
    private val sessionStore: SessionStore,
    session: PersistedSession,
) : ViewModel() {
    private val driverProfileId = session.driverProfileId

    private val _state = MutableStateFlow(
        HomeUiState(
            driverName = session.userName.orEmpty(),
            isOnline = session.isOnline,
        ),
    )
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var pollJob: Job? = null

    init {
        refresh(initial = true)
    }

    fun refresh(initial: Boolean = false) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = initial && it.buckets.offers.isEmpty() && it.buckets.activeTrip == null,
                    isRefreshing = !initial,
                    error = null,
                )
            }
            authRepository.refreshProfile().onFailure { error ->
                _state.update { it.copy(error = error.message) }
            }
            driverRepository.fetchTrips()
                .onSuccess { trips ->
                    val buckets = DriverTripBuckets.from(trips, driverProfileId)
                    _state.update {
                        it.copy(
                            buckets = buckets,
                            isLoading = false,
                            isRefreshing = false,
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = error.message,
                        )
                    }
                }
        }
    }

    fun setOnline(isOnline: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isTogglingOnline = true, error = null) }
            driverRepository.setOnline(isOnline)
                .onSuccess { profile ->
                    sessionStore.setOnline(profile.isOnline)
                    _state.update { it.copy(isOnline = profile.isOnline, isTogglingOnline = false) }
                    if (profile.isOnline) startPolling() else stopPolling()
                    refresh()
                }
                .onFailure { error ->
                    _state.update { it.copy(isTogglingOnline = false, error = error.message) }
                }
        }
    }

    fun onVisible() {
        if (_state.value.isOnline) startPolling()
    }

    fun onHidden() {
        stopPolling()
    }

    fun acceptTrip(trip: TripDto, onAccepted: (Long) -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true, error = null) }
            driverRepository.acceptTrip(trip.id)
                .onSuccess {
                    _state.update { it.copy(isRefreshing = false) }
                    refresh()
                    onAccepted(trip.id)
                }
                .onFailure { error ->
                    _state.update { it.copy(isRefreshing = false, error = error.message) }
                }
        }
    }

    private fun startPolling() {
        if (pollJob?.isActive == true) return
        pollJob = viewModelScope.launch {
            while (isActive) {
                delay(5_000)
                if (_state.value.isOnline) refresh()
            }
        }
    }

    private fun stopPolling() {
        pollJob?.cancel()
        pollJob = null
    }

    override fun onCleared() {
        stopPolling()
        super.onCleared()
    }
}