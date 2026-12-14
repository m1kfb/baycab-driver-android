package uk.co.baycab.driver.ui.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uk.co.baycab.driver.data.model.TripDto
import uk.co.baycab.driver.data.repository.DriverRepository
import uk.co.baycab.driver.domain.TripStatus

data class TripDetailUiState(
    val trip: TripDto? = null,
    val isLoading: Boolean = true,
    val isWorking: Boolean = false,
    val error: String? = null,
)

class TripDetailViewModel(
    private val tripId: Long,
    private val driverRepository: DriverRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(TripDetailUiState())
    val state: StateFlow<TripDetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = it.trip == null, error = null) }
            driverRepository.fetchTrip(tripId)
                .onSuccess { trip ->
                    _state.update { it.copy(trip = trip, isLoading = false) }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, error = error.message) }
                }
        }
    }

    fun accept(onAccepted: () -> Unit = {}) {
        viewModelScope.launch {
            _state.update { it.copy(isWorking = true, error = null) }
            driverRepository.acceptTrip(tripId)
                .onSuccess { trip ->
                    _state.update { it.copy(trip = trip, isWorking = false) }
                    onAccepted()
                }
                .onFailure { error ->
                    _state.update { it.copy(isWorking = false, error = error.message) }
                }
        }
    }

    fun decline(onDeclined: () -> Unit = {}) {
        viewModelScope.launch {
            _state.update { it.copy(isWorking = true, error = null) }
            driverRepository.declineTrip(tripId)
                .onSuccess {
                    _state.update { it.copy(isWorking = false) }
                    onDeclined()
                }
                .onFailure { error ->
                    _state.update { it.copy(isWorking = false, error = error.message) }
                }
        }
    }

    fun advanceStatus() {
        val trip = _state.value.trip ?: return
        val current = TripStatus.from(trip.status)
        val next = current.nextStatus ?: return
        viewModelScope.launch {
            _state.update { it.copy(isWorking = true, error = null) }
            driverRepository.transitionTrip(tripId, next)
                .onSuccess { updated ->
                    _state.update { it.copy(trip = updated, isWorking = false) }
                }
                .onFailure { error ->
                    _state.update { it.copy(isWorking = false, error = error.message) }
                }
        }
    }
}