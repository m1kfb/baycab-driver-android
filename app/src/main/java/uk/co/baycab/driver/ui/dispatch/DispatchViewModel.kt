package uk.co.baycab.driver.ui.dispatch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import uk.co.baycab.driver.data.model.TripDto
import uk.co.baycab.driver.data.SessionStore
import uk.co.baycab.driver.data.repository.AuthRepository
import uk.co.baycab.driver.data.repository.DriverRepository
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.domain.isActiveTrip
import uk.co.baycab.driver.domain.isTripOffer

data class DispatchUiState(
    val userName: String? = null,
    val driverProfileId: Long? = null,
    val isOnline: Boolean = false,
    val togglingOnline: Boolean = false,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
    val offers: List<TripDto> = emptyList(),
    val activeTrips: List<TripDto> = emptyList(),
    val recentTrips: List<TripDto> = emptyList(),
)

class DispatchViewModel(
    private val authRepository: AuthRepository,
    private val driverRepository: DriverRepository,
    private val sessionStore: SessionStore,
    private val userName: String?,
    private val driverProfileId: Long?,
    private val initialOnline: Boolean,
) : ViewModel() {
    private val _state = MutableStateFlow(
        DispatchUiState(
            userName = userName,
            driverProfileId = driverProfileId,
            isOnline = initialOnline,
        ),
    )
    val state: StateFlow<DispatchUiState> = _state.asStateFlow()

    private var pollJob: Job? = null

    init {
        refresh(showFullScreenLoading = true)
        if (initialOnline) {
            startPolling()
        }
    }

    fun refresh(showFullScreenLoading: Boolean = false) {
        viewModelScope.launch {
            if (showFullScreenLoading) {
                _state.update { it.copy(loading = true, error = null) }
            } else {
                _state.update { it.copy(refreshing = true, error = null) }
            }
            authRepository.refreshProfile()
                .onSuccess { user ->
                    _state.update {
                        it.copy(
                            userName = user.name,
                            driverProfileId = user.driverProfile?.id,
                            isOnline = user.driverProfile?.isOnline ?: it.isOnline,
                        )
                    }
                }
            driverRepository.trips()
                .onSuccess { trips -> partitionTrips(trips) }
                .onFailure { err ->
                    _state.update { it.copy(error = err.message) }
                }
            _state.update { it.copy(loading = false, refreshing = false) }
        }
    }

    fun toggleOnline() {
        val target = !_state.value.isOnline
        viewModelScope.launch {
            _state.update { it.copy(togglingOnline = true, error = null) }
            driverRepository.setOnline(target)
                .onSuccess { profile ->
                    sessionStore.setOnline(profile.isOnline)
                    _state.update { it.copy(isOnline = profile.isOnline, togglingOnline = false) }
                    if (profile.isOnline) {
                        startPolling()
                        refresh()
                    } else {
                        stopPolling()
                    }
                }
                .onFailure { err ->
                    _state.update { it.copy(togglingOnline = false, error = err.message) }
                }
        }
    }

    private fun partitionTrips(trips: List<TripDto>) {
        val profileId = _state.value.driverProfileId
        val offers = mutableListOf<TripDto>()
        val active = mutableListOf<TripDto>()
        val recent = mutableListOf<TripDto>()
        trips.forEach { trip ->
            val status = TripStatus.from(trip.status)
            when {
                isTripOffer(trip.driverProfileId, status) -> offers += trip
                isActiveTrip(trip.driverProfileId, profileId, status) -> active += trip
                else -> recent += trip
            }
        }
        _state.update {
            it.copy(
                offers = offers,
                activeTrips = active,
                recentTrips = recent.take(8),
                error = null,
            )
        }
    }

    private fun startPolling() {
        if (pollJob?.isActive == true) return
        pollJob = viewModelScope.launch {
            while (isActive) {
                delay(5_000)
                if (_state.value.isOnline) {
                    driverRepository.trips()
                        .onSuccess { trips -> partitionTrips(trips) }
                }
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

    companion object {
        fun factory(
            authRepository: AuthRepository,
            driverRepository: DriverRepository,
            sessionStore: SessionStore,
            userName: String?,
            driverProfileId: Long?,
            isOnline: Boolean,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                DispatchViewModel(
                    authRepository,
                    driverRepository,
                    sessionStore,
                    userName,
                    driverProfileId,
                    isOnline,
                ) as T
        }
    }
}